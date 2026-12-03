#!/usr/bin/env python3
"""Proxy institucional loopback con marca privada obligatoria."""
import http.client
import re
import os
import stat
from pathlib import Path
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import urlsplit

PREFIX = '/WebEducativa'
ROUTES = set('login panel perfil estudiantes docentes clave salir restablecer mfa'.split())
ROUTES.update(('it/panel', 'it/usuarios', 'it/auditoria'))
for group, names in {
    'portal': 'panel comunicados reportes boleta configuracion ciclo',
    'operaciones': 'horarios rubrica evaluaciones calificaciones asistencia solicitudes resultados recuperaciones',
    'academico': 'configuracion secciones cursos ofertas apoderados matriculas asignaciones tutorias fichas',
}.items():
    ROUTES.update(group + '/' + n for n in names.split())
ASSETS = {'/assets/' + p for p in (
    'css/demo.css', 'css/institucional.css', 'css/it.css', 'js/institucional.js',
    'js/academico.js', 'js/operaciones.js', 'js/portal.js',
    'vendor/bootstrap/bootstrap.min.css', 'vendor/bootstrap/bootstrap.bundle.min.js',
    'img/iconos.svg')}

TOKEN_HEADER = 'X-EduGestion-Proxy-Token'
TOKEN_PATH = Path.home() / '.config/edugestion/proxy.properties'

def load_token():
    """No imprimir valores ni errores que puedan incluir configuración privada."""
    try:
        fd = os.open(str(TOKEN_PATH), os.O_RDONLY | os.O_NOFOLLOW)
        with os.fdopen(fd, 'r', encoding='ascii') as source:
            info = os.fstat(source.fileno())
            if not stat.S_ISREG(info.st_mode) or info.st_uid != os.getuid() or stat.S_IMODE(info.st_mode) != 0o600:
                raise ValueError()
            raw = source.read(4097)
        if len(raw) > 4096:
            raise ValueError()
        values = []
        for line in raw.splitlines():
            line = line.strip()
            if not line or line.startswith(('#', '!')):
                continue
            match = re.fullmatch(r'EDUGESTION_PROXY_TOKEN\s*[=:]\s*([a-f0-9]{64})', line)
            if not match:
                raise ValueError()
            values.append(match.group(1))
        if len(values) != 1:
            raise ValueError()
        return values[0]
    except (OSError, ValueError, UnicodeError):
        raise RuntimeError('Configuración privada del proxy ausente o inválida.') from None

def backend_preflight():
    token = load_token()
    for value, expected in ((token, 200), ('0' * 64 if token != '0' * 64 else '1' * 64, 403)):
        conn = http.client.HTTPConnection('127.0.0.1', 8080, timeout=10)
        try:
            conn.request('GET', PREFIX + '/institucional/login', headers={TOKEN_HEADER: value})
            response = conn.getresponse()
            response.read()
            if response.status != expected:
                raise RuntimeError('El backend no confirma el contrato de origen del proxy.')
        finally:
            conn.close()


def permitted(target, method):
    if method not in ('GET', 'POST') or not re.fullmatch(r'/[A-Za-z0-9/_.-]*', target):
        return False
    if '//' in target or any(p in ('.', '..') for p in target.split('/')):
        return False
    if not target.startswith(PREFIX + '/'):
        return False
    path = target[len(PREFIX):]
    if path in ASSETS:
        return method == 'GET'
    return path.startswith('/institucional/') and path[len('/institucional/'):] in ROUTES

class Proxy(BaseHTTPRequestHandler):
    server_version = 'EduGestionProxy'
    sys_version = ''
    timeout = 15

    def parse_request(self):
        if not super().parse_request():
            return False
        raw_target = self.requestline.split()[1]
        if raw_target != self.path:
            self.reject(403)
            return False
        return True

    def log_message(self, *_):
        pass

    def reject(self, code):
        self.send_response(code)
        self.send_header('Cache-Control', 'no-store')
        self.send_header('Content-Length', '0')
        self.send_header('Connection', 'close')
        self.end_headers()
        self.close_connection = True

    def do_GET(self):
        self.forward()

    def do_POST(self):
        self.forward()

    def forward(self):
        self.close_connection = True
        if not permitted(self.path, self.command):
            return self.reject(403)
        if self.headers.get_all('Transfer-Encoding') or len(self.headers.get_all('Content-Length', [])) > 1:
            return self.reject(400)
        if self.headers.get('Upgrade') or len(self.headers.get_all('Host', [])) != 1:
            return self.reject(400)
        try:
            token = load_token()
        except RuntimeError:
            return self.reject(503)
        try:
            size = int(self.headers.get('Content-Length', '0'))
        except ValueError:
            return self.reject(400)
        limit = 131072 if self.path.endswith('/portal/comunicados') else 16384
        if size < 0 or size > limit:
            return self.reject(413)
        if self.command == 'GET' and size:
            return self.reject(400)
        if self.command == 'POST' and self.headers.get_content_type() != 'application/x-www-form-urlencoded':
            return self.reject(415)
        body = self.rfile.read(size)
        if len(body) != size:
            return self.reject(400)
        # Nunca reenviar Host, Forwarded o X-Forwarded-* del visitante.
        headers = {'Host': '127.0.0.1:8080', 'Connection': 'close', 'Accept-Encoding': 'identity', TOKEN_HEADER: token}
        # Construcción desde cero: descarta TODAS las marcas del visitante, incluso duplicadas.
        for name in ('Accept', 'Content-Type'):
            if self.headers.get(name):
                headers[name] = self.headers[name]
        # Namespace público separado de cookies locales, incluidas sesiones IT.
        cookies = self.headers.get('Cookie', '')
        match = re.search(r'(?:^|;\s*)EDUGESTION_PUBLIC=([A-Za-z0-9._-]{1,256})(?:;|$)', cookies)
        if match:
            headers['Cookie'] = 'JSESSIONID=' + match.group(1)
        upstream = http.client.HTTPConnection('127.0.0.1', 8080, timeout=15)
        try:
            upstream.request(self.command, self.path, body=body, headers=headers)
            response = upstream.getresponse()
            payload = response.read(16 * 1024 * 1024 + 1)
            if len(payload) > 16 * 1024 * 1024:
                return self.reject(502)
            location = response.getheader('Location')
            if location:
                parts = urlsplit(location)
                if parts.scheme or parts.netloc:
                    if parts.scheme != 'http' or parts.netloc != '127.0.0.1:8080':
                        return self.reject(502)
                    location = parts.path
                if not permitted(location, 'GET'):
                    return self.reject(403)
            self.send_response(response.status)
            for name, value in response.getheaders():
                if name.lower() in ('content-type', 'content-disposition', 'x-content-type-options', 'content-security-policy', 'x-frame-options', 'referrer-policy'):
                    self.send_header(name, value)
                if name.lower() == 'set-cookie' and value.startswith('JSESSIONID='):
                    original = value
                    value = value.split(';', 1)[0].replace('JSESSIONID=', 'EDUGESTION_PUBLIC=', 1)
                    value += '; Path=/WebEducativa; Secure; HttpOnly; SameSite=Strict'
                    if 'max-age=0' in original.lower():
                        value += '; Max-Age=0'
                    self.send_header('Set-Cookie', value)
            if location:
                self.send_header('Location', location)
            self.send_header('Cache-Control', 'no-store')
            self.send_header('X-Robots-Tag', 'noindex, nofollow')
            self.send_header('Content-Length', str(len(payload)))
            self.send_header('Connection', 'close')
            self.end_headers()
            self.wfile.write(payload)
        except (OSError, http.client.HTTPException, ValueError):
            self.reject(502)
        finally:
            upstream.close()

if __name__ == '__main__':
    try:
        backend_preflight()
    except (RuntimeError, OSError, http.client.HTTPException):
        raise SystemExit('Proxy no iniciado: configuración privada o contrato backend inválido.') from None
    server = ThreadingHTTPServer(('127.0.0.1', 18080), Proxy)
    server.daemon_threads = True
    print('Proxy institucional en 127.0.0.1:18080; marca privada obligatoria.', flush=True)
    server.serve_forever()
