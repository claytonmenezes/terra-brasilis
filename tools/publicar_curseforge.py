#!/usr/bin/env python3
"""Envia uma versão do mod ao CurseForge.

  ./gradlew build
  python3 tools/publicar_curseforge.py novidades.md            # só simula: confere tudo e mostra o que iria
  python3 tools/publicar_curseforge.py novidades.md --enviar   # publica de verdade

O token fica fora do repositório, em ~/.gradle/gradle.properties (curseforgeToken=...), e nunca é mostrado.
"""
import argparse, json, sys, urllib.error, urllib.request, uuid, zipfile
from pathlib import Path

API = 'https://minecraft.curseforge.com/api'
PROJETO = 1876190
DEPENDENCIAS = [('geckolib', 'requiredDependency'), ('curios', 'requiredDependency'),
                ('terrablender-neoforge', 'requiredDependency'), ('guideme', 'optionalDependency'),
                ('jade', 'optionalDependency'), ('jei', 'optionalDependency')]
RAIZ = Path(__file__).resolve().parent.parent


def propriedades(arquivo):
    linhas = (l.strip() for l in arquivo.read_text(encoding='utf-8').splitlines())
    return {k.strip(): v.strip() for k, _, v in (l.partition('=') for l in linhas if '=' in l and l[0] not in '#!')}


class SemRedirecionar(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *a):  # não levar o token para outro endereço
        return None


def chama(caminho, token, corpo=None, tipo=None):
    pedido = urllib.request.Request(API + caminho, data=corpo, headers={'X-Api-Token': token, 'User-Agent': 'curl/8'})
    if tipo:
        pedido.add_header('Content-Type', tipo)
    try:
        with urllib.request.build_opener(SemRedirecionar).open(pedido, timeout=180) as r:
            return json.load(r)
    except urllib.error.HTTPError as e:
        sys.exit(f'CurseForge respondeu {e.code}: {e.read()[:500].decode(errors="replace")}')


def main():
    p = argparse.ArgumentParser(description='Envia uma versão do mod ao CurseForge (sem --enviar, só simula).')
    p.add_argument('novidades', type=Path, help='arquivo Markdown com as novidades da versão')
    p.add_argument('--tipo', choices=['release', 'beta', 'alpha'], default='release')
    p.add_argument('--enviar', action='store_true')
    a = p.parse_args()

    mod = propriedades(RAIZ / 'gradle.properties')
    versao, mc = mod['mod_version'], mod['minecraft_version']
    jar = RAIZ / 'build/libs' / f"{mod['mod_id']}-{versao}.jar"
    if not jar.exists():
        sys.exit(f'Falta {jar}: rode ./gradlew build')
    with zipfile.ZipFile(jar) as z:
        if f'version="{versao}"' not in z.read('META-INF/neoforge.mods.toml').decode().replace(' ', ''):
            sys.exit('A versão dentro do jar não bate com a do gradle.properties')
    novidades = a.novidades.read_text(encoding='utf-8').strip()
    if not novidades:
        sys.exit('O arquivo de novidades está vazio')
    segredo = Path.home() / '.gradle/gradle.properties'
    token = propriedades(segredo).get('curseforgeToken') if segredo.exists() else None
    if not token:
        sys.exit(f'Falta curseforgeToken em {segredo}')

    tipos = {t['slug']: t['id'] for t in chama('/game/version-types', token)}
    versoes = {(v['gameVersionTypeID'], v['name']): v['id'] for v in chama('/game/versions', token)}
    quero = [('minecraft-' + mc.replace('.', '-'), mc), ('modloader', 'NeoForge'), ('java', 'Java 25'),
             ('environment', 'Client'), ('environment', 'Server')]
    ids = []
    for tipo, nome in quero:
        achado = versoes.get((tipos.get(tipo), nome))
        if achado is None:
            sys.exit(f'O CurseForge não tem a versão {nome} ({tipo})')
        ids.append(achado)

    dados = {'changelog': novidades, 'changelogType': 'markdown', 'displayName': f"{mod['mod_name']} {versao} (NeoForge {mc})",
             'gameVersions': ids, 'releaseType': a.tipo,
             'relations': {'projects': [{'slug': s, 'type': t} for s, t in DEPENDENCIAS]}}
    print(f'{jar.name} ({jar.stat().st_size / 1e6:.1f} MB)')
    print(json.dumps(dados, indent=2, ensure_ascii=False))
    if not a.enviar:
        print('\nSimulação: nada foi enviado. Use --enviar para publicar.')
        return

    b = uuid.uuid4().hex
    corpo = (f'--{b}\r\nContent-Disposition: form-data; name="metadata"\r\nContent-Type: application/json\r\n\r\n'.encode()
             + json.dumps(dados).encode()
             + f'\r\n--{b}\r\nContent-Disposition: form-data; name="file"; filename="{jar.name}"\r\n'
               'Content-Type: application/java-archive\r\n\r\n'.encode()
             + jar.read_bytes() + f'\r\n--{b}--\r\n'.encode())
    r = chama(f'/projects/{PROJETO}/upload-file', token, corpo, f'multipart/form-data; boundary={b}')
    print(f"\nEnviado: arquivo {r['id']}. O CurseForge ainda vai analisar antes de aparecer.")


if __name__ == '__main__':
    main()
