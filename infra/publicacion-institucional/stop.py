#!/usr/bin/env python3
"""Detiene solo procesos identificados en los dos puertos exclusivos."""
import os
import signal
import subprocess
from pathlib import Path
base = Path(__file__).resolve().parent
for port in (18081, 18080):
    result = subprocess.run(['lsof', '-nP', '-t', '-iTCP:'+str(port), '-sTCP:LISTEN'], capture_output=True, text=True)
    for raw in set(result.stdout.split()):
        if not raw.isdigit():
            continue
        pid = int(raw)
        info = subprocess.run(['ps', '-p', raw, '-o', 'command='], capture_output=True, text=True).stdout.strip()
        expected = ('cloudflared' in info and '--metrics 127.0.0.1:18081' in info and '--url http://127.0.0.1:18080' in info) if port == 18081 else (str(base / 'proxy.py') in info)
        if not expected:
            raise SystemExit('No se detiene un proceso ajeno o no reconocido en puerto '+str(port))
        try:
            os.kill(pid, signal.SIGTERM)
            print('Detenido proceso propio en puerto '+str(port))
        except ProcessLookupError:
            pass
