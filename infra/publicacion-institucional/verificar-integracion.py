#!/usr/bin/env python3
"""Solo integración nueva. Sin credenciales, escrituras SQL ni suites de Etapa A."""
import http.client
import threading
from html.parser import HTMLParser
from http.server import ThreadingHTTPServer
from unittest.mock import patch
from urllib.parse import urlencode
import proxy

class Inputs(HTMLParser):
    csrf = None
    def handle_starttag(self, tag, attrs):
        values = dict(attrs)
        if tag == 'input' and values.get('name') == 'csrf':
            self.csrf = values.get('value')

def request(method, path, body=None, headers=None, duplicates=False):
    conn = http.client.HTTPConnection('127.0.0.1', 18080, timeout=20)
    if duplicates:
        conn.putrequest(method, path)
        conn.putheader('X-EduGestion-Proxy-Token', 'falso')
        conn.putheader('x-edugestion-proxy-token', 'otra-marca')
        conn.putheader('X_EduGestion_Proxy_Token', 'alias-falso')
        conn.putheader('Forwarded', 'for=cliente')
        conn.endheaders()
    else:
        conn.request(method, path, body=body, headers=headers or {})
    res = conn.getresponse()
    result = res.status, res.getheaders(), res.read()
    conn.close()
    return result

proxy.backend_preflight()
server = ThreadingHTTPServer(('127.0.0.1', 18080), proxy.Proxy)
thread = threading.Thread(target=server.serve_forever, daemon=True)
thread.start()
real_connection = http.client.HTTPConnection
observed = []
class Capture:
    def __init__(self, *args, **kwargs):
        self.connection = real_connection(*args, **kwargs)
    def request(self, method, path, body=None, headers=None):
        observed.append(headers.copy())
        self.connection.request(method, path, body, headers)
    def getresponse(self):
        return self.connection.getresponse()
    def close(self):
        self.connection.close()
# Patch solo conexión hacia 8080; el cliente de prueba conserva HTTPConnection real.
class BackendCapture:
    def __new__(cls, host, port=None, *args, **kwargs):
        return Capture(host, port, *args, **kwargs) if port == 8080 else real_connection(host, port, *args, **kwargs)
try:
    with patch.object(proxy.http.client, 'HTTPConnection', BackendCapture):
        status, headers, body = request('GET', proxy.PREFIX + '/institucional/login', duplicates=True)
    assert status == 200, 'Marca inyectada no aceptada'
    token = proxy.load_token()
    assert len(observed) == 1, 'Número inesperado de peticiones'
    sent = observed[0]
    assert sent.get(proxy.TOKEN_HEADER) == token, 'Token incorrecto hacia backend'
    assert len([name for name in sent if name.lower() == proxy.TOKEN_HEADER.lower()]) == 1, 'Marca duplicada'
    assert not any(name.lower() in ('forwarded', 'x_edugestion_proxy_token') for name in sent), 'Cabecera cliente reenviada'
    assert token.encode() not in body and all(token not in value for _, value in headers), 'Secreto en respuesta'
    cookie = next(value for name, value in headers if name.lower() == 'set-cookie').split(';')[0]
    form = Inputs()
    form.feed(body.decode('utf-8'))
    assert form.csrf, 'Formulario sin CSRF'
    # InstitutionServlet rechaza longitud >128 ANTES de llamar a CoreService.
    # Así se valida POST + sesión + CSRF sin buscar usuario ni registrar intentos.
    status, _, _ = request('POST', proxy.PREFIX + '/institucional/login',
        urlencode({'csrf': form.csrf, 'usuario': '', 'password': 'x' * 129}),
        {'Content-Type':'application/x-www-form-urlencoded', 'Cookie':cookie})
    assert status == 401, 'Login POST no recorrió el rechazo previo a base de datos'
    with patch.object(proxy, 'load_token', side_effect=RuntimeError('configuración inválida')):
        assert request('GET', proxy.PREFIX + '/institucional/login')[0] == 503, 'Fallo abierto sin token'
    print('OK: contrato backend válido/inválido; marca única obligatoria; falsificaciones descartadas; sin fuga de token; login POST+CSRF sin acceso SQL; configuración inválida 503.')
    print('PENDIENTE: autenticación real por rol y reutilización de sesión IT local (sin sesiones autorizadas).')
finally:
    server.shutdown()
    server.server_close()
    thread.join()
