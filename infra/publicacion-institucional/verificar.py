#!/usr/bin/env python3
"""Pruebas sin POST al backend ni uso de credenciales. Servidor temporal loopback."""
import http.client
import threading
from http.server import ThreadingHTTPServer
from proxy import Proxy, permitted

bad = [
 '/WebEducativa/institucional/it/panel',
 '/WebEducativa/institucional/it/usuarios',
 '/WebEducativa/institucional/it/auditoria',
 '/WebEducativaTest/institucional/login',
 '/WebEducativa/', '/WebEducativa/index.jsp',
 '/WebEducativa/WEB-INF/web.xml', '/WebEducativa/.git/config',
 '/WebEducativa/institucional/../institucional/login',
 '/WebEducativa/institucional/%2e%2e/login',
 '/WebEducativa/institucional/%252e%252e/login',
 '/WebEducativa/institucional//login',
 '/WebEducativa/institucional/login;jsessionid=abc',
 '/WebEducativa/institucional/login?x=1',
 '/WebEducativa/institucional/login/',
 '/WebEducativa/institucional/LOGIN',
 '/WebEducativa/institucional\\login',
 'http://127.0.0.1:8080/WebEducativa/institucional/login',
 '//WebEducativa/institucional/login',
 '/WebEducativa/assets/js/demo.js',
 '/WebEducativa/institucional/login%00',
]
assert all(not permitted(path, 'GET') for path in bad)
assert not permitted('/WebEducativa/institucional/login', 'TRACE')
server = ThreadingHTTPServer(('127.0.0.1', 18080), Proxy)
thread = threading.Thread(target=server.serve_forever, daemon=True)
thread.start()
def request(method, path, body=None, headers=None):
    conn = http.client.HTTPConnection('127.0.0.1', 18080, timeout=20)
    conn.request(method, path, body, headers or {})
    res = conn.getresponse()
    result = res.status, dict(res.getheaders()), res.read()
    conn.close()
    return result
try:
    for path in bad:
        assert request('GET', path)[0] == 403, path
    assert request('POST', '/WebEducativa/institucional/login', 'usuario=no-enviar&password=no-enviar')[0] == 403
    assert request('POST', '/WebEducativa/institucional/panel', '', {'Transfer-Encoding':'chunked'})[0] == 400
    assert request('POST', '/WebEducativa/institucional/panel', '', {'Content-Length':'999999'})[0] == 413
    status, headers, body = request('GET', '/WebEducativa/institucional/login')
    assert status == 200, status
    cookie = headers['Set-Cookie']
    assert cookie.startswith('EDUGESTION_PUBLIC=')
    assert all(flag in cookie for flag in ('Secure', 'HttpOnly', 'SameSite=Strict'))
    assert 'GlassFish' not in str(headers)
    assert request('GET', '/WebEducativa/assets/css/institucional.css')[0] == 200
    status, headers, _ = request('GET', '/WebEducativa/institucional/panel')
    assert status in (302, 303), status
    assert headers['Location'] == '/WebEducativa/institucional/login'
    print('OK: 21 rutas bloqueadas, métodos, login POST, framing, tamaño, login GET, cookie, CSS y redirección anónima.')
finally:
    server.shutdown()
    server.server_close()
    thread.join()
