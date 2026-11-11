// Construtor dos modelos 3D das ferramentas de aço de nióbio (rodado dentro do Blockbench via MCP).
// Cada ferramenta é desenhada "em pé" (cabo embaixo, cabeça em cima) e todas as peças são giradas
// -45° em Z em torno de (8,8,8), ficando na mesma diagonal dos ícones vanilla (handheld).
// Textura: paleta compartilhada textures/item/niobium_steel_3d.png (amostras 4x4, ver art/gen_tools_3d_texture.py).

const TEX_PATH = '/mnt/dados/Repos/Minecraft/terra-brasilis/src/main/resources/assets/terrabrasilis/textures/item/niobium_steel_3d.png';
const R = {blade: [0, 0], mid: [1, 0], dark: [2, 0], edge: [3, 0], wood: [0, 1], cord: [1, 1], anod: [2, 1], wooddark: [3, 1]};

function makeTools(tex) {
  const uv = (n, flip, rot) => {
    // tons uniformes (uma coluna da amostra de degradê) para placas sem "listras"
    if (n === 'light') return {uv: [2, 0, 3, 4], texture: tex.uuid, rotation: rot || 0};
    if (n === 'steel') return {uv: [1, 0, 2, 4], texture: tex.uuid, rotation: rot || 0};
    const [bx, by] = R[n];
    const u = flip ? [bx * 4 + 4, by * 4, bx * 4, by * 4 + 4] : [bx * 4, by * 4, bx * 4 + 4, by * 4 + 4];
    return {uv: u, texture: tex.uuid, rotation: rot || 0};
  };
  const add = (name, from, to, f) => {
    const faces = {};
    for (const d of ['north', 'south', 'east', 'west', 'up', 'down']) faces[d] = uv(...(f[d] || f.all));
    return new Cube({name, from, to, origin: [8, 8, 8], rotation: [0, 0, -45], faces}).init();
  };
  const all = n => ({all: [n]});
  const plate = {all: ['steel'], south: ['light'], north: ['light'], up: ['edge'], down: ['dark']};
  const edge = {all: ['edge'], down: ['dark']};
  const anod = {all: ['anod', false, 270]};

  // cabo de madeira com anéis de aço e ponteira anodizada
  const handle = (top) => {
    add('ponteira', [7.15, -3.6, 7.15], [8.85, -3, 8.85], anod);
    add('cabo', [7.35, -3, 7.35], [8.65, top, 8.65], {all: ['wood', false, 90], up: ['wooddark'], down: ['wooddark']});
    [-1.8, top - 1.2].forEach((y, i) => add('anel' + i, [7.2, y, 7.2], [8.8, y + 0.45, 8.8], all('mid')));
  };

  return {
    pickaxe() {
      handle(13);
      add('alvado', [6.8, 12.6, 6.8], [9.2, 16.4, 9.2], {all: ['mid'], up: ['dark'], down: ['dark']});
      add('gema', [7.4, 13.6, 6.6], [8.6, 15.2, 9.4], anod);
      // braço longo em gancho (lado esquerdo), curvando para baixo
      add('gancho1', [3.6, 13.8, 7.25], [6.8, 16, 8.75], plate);
      add('gancho2', [1.6, 12.8, 7.35], [3.6, 15.6, 8.65], plate);
      add('gancho3', [0.4, 10.8, 7.45], [2, 13.4, 8.55], plate);
      add('gancho_ponta', [0.1, 9.2, 7.6], [1.2, 10.8, 8.4], edge);
      add('veio', [2.2, 15.6, 7.6], [6.8, 16.15, 8.4], anod);
      // martelo curto e rombudo (lado direito)
      add('martelo', [9.2, 13.2, 7.1], [11.8, 16, 8.9], plate);
      add('martelo_face', [11.8, 12.8, 6.9], [12.8, 16.4, 9.1], {all: ['dark'], east: ['mid']});
    },
    axe() {
      handle(12);
      add('alvado', [6.8, 11, 6.8], [9.2, 16, 9.2], {all: ['mid'], up: ['dark'], down: ['dark']});
      add('gema', [7.4, 12.6, 6.6], [8.6, 14.4, 9.4], anod);
      add('espigao', [7.5, 16, 7.5], [8.5, 17.6, 8.5], edge);
      for (const s of [-1, 1]) {
        const m = (a, b) => s < 0 ? [a, b] : [16 - b, 16 - a];
        const tag = s < 0 ? '_e' : '_d';
        // leque: cada fatia mais afastada do cabo é mais alta e mais fina
        const fatias = [[4.8, 6.8, 12.4, 14.8, 0.4], [3.4, 4.8, 11.3, 15.8, 0.35], [2.4, 3.4, 10.2, 16.9, 0.3]];
        fatias.forEach(([a, b, y0, y1, t], i) => {
          const [x0, x1] = m(a, b);
          add('lamina' + i + tag, [x0, y0, 8 - t], [x1, y1, 8 + t], plate);
        });
        const [g0, g1] = m(1.8, 2.4);
        add('gume' + tag, [g0, 9.6, 7.8], [g1, 17.5, 8.2], edge);
        const [v0, v1] = m(3.6, 4.6);
        add('veio' + tag, [v0, 12.6, 7.6], [v1, 14.6, 8.4], anod);
      }
    },
    shovel() {
      handle(10);
      add('pescoco', [7.2, 10, 7.2], [8.8, 11.6, 8.8], {all: ['mid'], up: ['dark'], down: ['dark']});
      add('pa1', [5, 11.6, 7.6], [11, 16, 8.4], plate);
      add('pa2', [5.8, 16, 7.65], [10.2, 17.5, 8.35], plate);
      add('pa3', [6.8, 17.5, 7.7], [9.2, 18.8, 8.3], plate);
      add('ponta', [7.5, 18.8, 7.75], [8.5, 19.8, 8.25], edge);
      add('fio_e', [4.6, 11.6, 7.7], [5, 16, 8.3], edge);
      add('fio_d', [11, 11.6, 7.7], [11.4, 16, 8.3], edge);
      add('veio', [7.7, 12, 7.5], [8.3, 17, 8.5], anod);
    },
    hoe() {
      handle(13);
      add('alvado', [7, 12.6, 7], [9, 16, 9], {all: ['mid'], up: ['dark'], down: ['dark']});
      add('gema', [7.5, 13.4, 6.8], [8.5, 15, 9.2], anod);
      add('braco', [3.6, 14, 7.3], [7, 15.6, 8.7], plate);
      add('veio', [3.6, 15.6, 7.6], [7, 16.1, 8.4], anod);
      // lâmina larga descendo (o "L")
      add('lamina', [1.4, 9.6, 7.6], [4.6, 15.6, 8.4], plate);
      add('gume', [1.4, 8.8, 7.7], [4.6, 9.6, 8.3], edge);
      add('talao', [9, 14, 7.4], [10.2, 15.6, 8.6], {all: ['dark']});
    },
  };
}
