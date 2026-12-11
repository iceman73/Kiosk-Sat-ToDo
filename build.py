#!/usr/bin/env python3
import argparse, pathlib, subprocess, tempfile, sys
p=argparse.ArgumentParser(); p.add_argument('--sdk',type=pathlib.Path); p.add_argument('--version'); p.add_argument('--android-platform',default='35'); args=p.parse_args()
root=pathlib.Path(__file__).resolve().parent
with tempfile.TemporaryDirectory(prefix='ks-sdk-') as tmp:
    sdk=args.sdk.resolve() if args.sdk else pathlib.Path(tmp)/'sdk'
    if not args.sdk:
        subprocess.run(['git','clone','--depth','1','https://github.com/jxlarrea/kiosk-satellite-plugins.git',str(sdk)],check=True)
    subprocess.run([sys.executable,str(sdk/'tools'/'build.py'),str(root),'--android-platform',args.android_platform]+(['--version',args.version] if args.version else []),check=True)
