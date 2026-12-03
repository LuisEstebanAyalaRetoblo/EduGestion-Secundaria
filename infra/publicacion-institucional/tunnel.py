#!/usr/bin/env python3
"""Activación explícita; nunca se ejecuta al preparar o consultar estado."""
import argparse
import http.client
import subprocess
import tempfile
import json
import os
import stat
from pathlib import Path
from proxy import backend_preflight

parser = argparse.ArgumentParser()
parser.add_argument('--autorizar-publicacion', action='store_true')
mode = parser.add_mutually_exclusive_group(required=True)
mode.add_argument('--allowed-mail', action='append')
mode.add_argument('--sin-pin', action='store_true')
args = parser.parse_args()
if not args.autorizar_publicacion:
    parser.error('Se requiere autorización expresa de publicación.')
import re
if any(not re.fullmatch(r'[A-Za-z0-9._+%-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}', address) for address in (args.allowed_mail or [])):
    parser.error('Indique correos individuales; no dominios comodín.')
if args.sin_pin:
    # Solo se crea tras validar integración IT con segundo factor en EduGestión.
    receipt = Path.home() / '.config/edugestion/publicacion-sin-pin.json'
    try:
        info = receipt.lstat()
        if not stat.S_ISREG(info.st_mode) or info.st_uid != os.getuid() or stat.S_IMODE(info.st_mode) != 0o600:
            raise ValueError()
        verified = json.loads(receipt.read_text())
        if verified.get('it_mfa_integration_verified') is not True or not verified.get('backend_commit'):
            raise ValueError()
    except (OSError, ValueError, TypeError):
        raise SystemExit('Sin PIN bloqueado: falta validar y registrar integración MFA IT de EduGestión.') from None
try:
    backend_preflight()
    conn = http.client.HTTPConnection('127.0.0.1', 18080, timeout=10)
    conn.request('GET', '/WebEducativa/institucional/login')
    res = conn.getresponse()
    res.read()
    if res.status != 200 or not res.getheader('Server', '').startswith('EduGestionProxy'):
        raise RuntimeError()
    conn.close()
except Exception:
    raise SystemExit('Túnel no iniciado: backend o proxy local no disponible/verificado.') from None
with tempfile.TemporaryDirectory(prefix='edugestion-tunnel-') as directory:
    config = Path(directory) / 'config.yml'
    config.write_text('{}\n')
    command = ['cloudflared', 'tunnel', '--config', str(config), '--no-autoupdate',
               '--metrics', '127.0.0.1:18081', '--url', 'http://127.0.0.1:18080']
    for address in (args.allowed_mail or []):
        command.extend(['--allowed-mail', address])
    print('Túnel exclusivo en primer plano. URL vigente en la salida; Ctrl-C para detener.', flush=True)
    try:
        raise SystemExit(subprocess.call(command))
    except KeyboardInterrupt:
        pass
