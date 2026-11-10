# Terra Brasilis — Fatia 1: Saci + Nióbio (Design)

**Data:** 2026-11-10
**Status:** aguardando revisão

## 1. Visão geral

**Terra Brasilis** (mod ID `terrabrasilis`) é um mod de conteúdo para Minecraft com tema de **folclore brasileiro** (mobs) e **minerais brasileiros reais** (minérios). O objetivo é fugir dos temas saturados (medieval, grego, mítico genérico) mantendo a pegada de aventura/fantasia.

O mod é construído em **fatias verticais**: cada fatia entrega um material completo + uma criatura do folclore, atravessando todos os sistemas (worldgen, blocos, itens, equipamento, mob, arte). Esta é a **Fatia 1: Saci + Nióbio**, que também estabelece a base técnica e os padrões que as próximas fatias repetem.

### Fora de escopo desta fatia
- Comidas.
- Outros minérios/mobs (Iara, Boitatá, Turmalina, Topázio etc.).
- Receitas de upgrade na mesa de ferraria (só a preparação via tag — ver §4.6).
- Sons próprios (usamos sons vanilla com pitch alterado).

## 2. Plataforma e dependências

| Item | Decisão |
|---|---|
| Loader | **NeoForge**, versão estável mais recente do Minecraft (verificar no início; Curios já suporta 26.3) |
| Build | Template oficial NeoForge com **ModDevGradle** |
| Java | Versão exigida pelo Minecraft alvo (provavelmente Java 25 — confirmar) |
| Pacote Java | `com.terrabrasilis` |
| **GeckoLib** | Dependência **obrigatória** — Saci animado, armadura 3D, gorro |
| **Curios API** | Dependência **obrigatória** — gorro do Saci como acessório |
| Idiomas | `pt_br` (principal) e `en_us` |
| VCS | git, na pasta `/mnt/dados/Repos/Minecraft` |

Antes de começar: confirmar que GeckoLib e Curios têm builds NeoForge para a versão escolhida; se uma delas não tiver, usar a versão mais recente suportada por ambas.

## 3. Arquitetura

### 3.1 Organização por funcionalidade

```
com.terrabrasilis
├── TerraBrasilis.java     ← entrypoint; registra DeferredRegisters e listeners
├── registry/              ← ModBlocks, ModItems, ModEntities, ModSounds, ModCreativeTabs, ModTags
├── niobio/                ← materiais (tool tier, armor material), itens, Facão
├── saci/                  ← entidade + máquina de estados, peneira (item + projétil), gorro, dash (lógica servidor)
├── client/                ← renderers GeckoLib (Saci, armadura, gorro via Curios), keybind do dash, partículas
├── network/               ← payload do dash (cliente → servidor)
└── datagen/               ← receitas, modelos, blockstates, loot, tags, lang, worldgen, biome modifiers
```

Cada material e cada criatura vive em seu próprio pacote; fatias futuras adicionam pacotes novos sem alterar os existentes.

### 3.2 Datagen
Todo recurso JSON (receitas, modelos de item/bloco, blockstates, loot tables, tags, traduções, configured/placed features, biome modifiers) é **gerado por código** via data generators do NeoForge. JSON escrito à mão só onde o datagen não cobre (ex.: arquivos GeckoLib exportados do Blockbench).

### 3.3 Arte
- Fontes Blockbench (`.bbmodel`) versionadas em `art/`.
- Exportações (texturas PNG, `.geo.json`, `.animation.json`) em `src/main/resources/assets/terrabrasilis/`.
- Produzidas por Claude via **Blockbench MCP** (https://github.com/RenasDemirbas/BlockBenchMCP). Requer Blockbench ≥ 5.2 + plugin + registro do MCP no Claude Code (feito pelo usuário; no Linux a janela fica visível).
- Até a etapa de arte, usar texturas/modelos **provisórios** com os mesmos caminhos dos finais, para a troca não exigir mudança de código.

## 4. Nióbio

### 4.1 Conceito
Na realidade, ~90% do nióbio vira ferronióbio para **microligar aço**, deixando-o mais resistente. O mod reflete isso: o nióbio não vira equipamento sozinho, ele **fortalece o ferro**, formando **Aço de Nióbio**.

**Identidade visual:** cinza-chumbo metálico com detalhes de **nióbio anodizado** (iridescente azul/roxo).

### 4.2 Blocos e itens

| ID | Nome (pt_br) | Notas |
|---|---|---|
| `niobium_ore` | Minério de Nióbio | Pedra. Exige picareta de **ferro** ou melhor (`needs_iron_tool`). Dropa 1 Nióbio Bruto; afetado por Fortuna |
| `deepslate_niobium_ore` | Minério de Nióbio de Ardósia | Idem |
| `raw_niobium` | Nióbio Bruto | Funde **apenas no alto-forno** |
| `niobium_ingot` | Lingote de Nióbio | Só para liga e armazenamento |
| `niobium_steel_ingot` | Lingote de Aço de Nióbio | Base das receitas de equipamento; material de reparo na bigorna |
| `raw_niobium_block` | Bloco de Nióbio Bruto | 9 ↔ 1 |
| `niobium_block` | Bloco de Nióbio | 9 ↔ 1 |
| `niobium_steel_block` | Bloco de Aço de Nióbio | 9 ↔ 1; base de sinalizador (`beacon_base_blocks`) |

### 4.3 Receitas de processamento
- Alto-forno: `raw_niobium` → `niobium_ingot`; minérios (silk touch) → `niobium_ingot`. **Sem** receita de fornalha comum.
- Bancada (sem formato): **1 `niobium_ingot` + 3 `iron_ingot` → 4 `niobium_steel_ingot`**.
- Blocos de armazenamento: receitas padrão 3×3 e reversas.

### 4.4 Equipamento de Aço de Nióbio
Set completo: **capacete, peitoral, calças, botas, espada, machado, picareta, pá, enxada, Facão**. Receitas no formato vanilla usando `niobium_steel_ingot` + gravetos.

**Números** (nível entre ferro e diamante):

| | Ferro | **Aço de Nióbio** | Diamante |
|---|---|---|---|
| Durabilidade ferramentas | 250 | **750** | 1561 |
| Velocidade de mineração | 6 | **7** | 8 |
| Dano da espada | 6 | **6.5** | 7 |
| Armadura (capacete/peito/calças/botas) | 2/6/5/2 | **2/7/6/2 (17)** | 3/8/6/3 |
| Resistência (toughness) | 0 | **1** | 2 |
| Encantabilidade ferramentas / armadura | 14 / 9 | **16 / 12** | 10 / 10 |
| Multiplicador de durabilidade armadura | 15 | **24** | 33 |

- Tier de mineração igual ao do ferro (`incorrect_for_iron_tool`): **não** minera obsidiana.
- Demais ferramentas seguem os modificadores de dano/velocidade vanilla de cada tipo, aplicados ao bônus do tier.

### 4.5 Facão de Aço de Nióbio (`niobium_steel_machete`)
- Dano 5.5, velocidade de ataque **2.0** (espada: 1.6).
- Quebra instantaneamente folhas, mato/grama alta, samambaias, cipós e teias.
- Ao quebrar um bloco de vegetação (tag `terrabrasilis:machete_cuttable`), quebra também os blocos da mesma tag num raio de 1 (cubo 3×3×3), consumindo 1 de durabilidade por bloco extra. Não ativa ao agachar (shift).
- Receita: diagonal — lingote de aço, lingote de aço, graveto.
- Conta como arma na mesa de encantamentos (encantamentos de espada).

### 4.6 Preparação para progressão
- Fatia 1: equipamento feito na **bancada normal**.
- Fatias seguintes: novos materiais via **mesa de ferraria**, aplicando upgrade sobre o item da etapa anterior.
- Todos os 10 itens do equipamento recebem a tag `terrabrasilis:upgradeable/niobium_steel`. Nenhuma receita de mesa de ferraria é criada nesta fatia.

### 4.7 Geração no mundo
Via configured/placed features + **biome modifiers** do NeoForge (gerados por datagen). Ambas as variantes (pedra/deepslate) por regra de substituição padrão.
- **Global** (overworld): Y −48 a 32, distribuição triangular, um pouco menos comum que o ferro na mesma faixa.
- **Bônus de savana** (`#minecraft:is_savanna`): veios extras entre Y −16 e 64.
- Valores iniciais de veios por chunk e tamanho são ajustados por teste em jogo (etapa 6), com o critério "achável sem sofrimento; mais fácil na savana".

## 5. Saci

### 5.1 Entidade (`saci`)
- Vida 16, muito rápido, **não causa dano**, não abre portas.
- Spawn: superfície de savanas, planícies e florestas; dia e noite; raro; grupos de 1. Chega com partículas de **redemoinho de folhas** e um **assobio**.
- Visual: menino negro de uma perna só, gorro vermelho, **cachimbo com fumaça** (partícula).
- Animações GeckoLib: `idle` (equilibrando numa perna), `hop` (andar/correr pulando), `steal`, `laugh`, `vanish` (rodopio).
- Sons: vanilla com pitch alterado para assobio e risada (provisório).

### 5.2 Máquina de estados

```
APPROACH ──► STEAL ──► FLEE (~10s) ──► VANISH (redemoinho, item perdido)
   │                     │
   └── apanhou ──────────┴──► morreu/capturado: devolve item + gorro
```

- **APPROACH:** persegue o jogador válido mais próximo (≤ ~24 blocos). Inválidos: criativo, espectador, jogador com o gorro equipado no slot Curios.
- **STEAL:** ao encostar, remove o **stack inteiro de um slot aleatório não vazio** do inventário principal. Nunca: item da mão principal (slot selecionado), mão secundária, armadura, slots Curios. Inventário sem item elegível → anima `laugh` e vai para VANISH sem item.
- **FLEE:** foge pulando, afastando-se do jogador. Se tomar dano em APPROACH, vai direto para FLEE (nunca combate).
- **VANISH:** após ~10s em FLEE, toca `vanish` e é removido junto com o item roubado.
- **Morte:** dropa o item roubado (se houver) e o **Gorro do Saci** (100%).
- O item roubado é persistido no NBT da entidade (sobrevive a unload de chunk e reinício do servidor).

### 5.3 Peneira (`sieve`)
- Craft (bancada, com formato): `graveto barbante graveto` / `barbante barbante barbante` / `graveto barbante graveto`. Empilha até 16.
- Item **arremessável** (projétil). Ao acertar um Saci: ele fica **capturado**: dropa o item roubado e o gorro e é removido com animação `vanish` (sem morrer). Ao errar/acertar outra coisa: dropa como item no chão.

### 5.4 Gorro do Saci (`saci_hat`)
- Acessório Curios no slot `head`; renderizado por cima do capacete.
- **Proteção:** Sacis ignoram o portador (não roubam).
- **Dash do redemoinho:** keybind (padrão `V`, configurável). Cliente envia payload; **servidor valida** (gorro equipado, cooldown, não está dentro de bloco sólido) e aplica impulso horizontal de ~5 blocos na direção do olhar, com partículas de redemoinho. Cooldown de 5s, controlado no servidor.

## 6. Erros e casos de borda
- Saci morre/capturado com o jogador de inventário cheio: o item **cai no chão** (sempre é dropado como entidade de item).
- Unload de chunk com Saci carregando item: item persiste no NBT.
- Dash: ignorado no servidor se em cooldown, sem gorro ou com colisão inválida; impossível de burlar pelo cliente.
- Multiplayer: roubo, captura e dash são decididos no servidor; cliente só renderiza/anima.

## 7. Testes
- **GameTests do NeoForge** (lógica):
  - Saci não rouba item da mão, mão secundária, armadura ou Curios.
  - Saci rouba stack inteiro de slot elegível.
  - Saci não persegue/rouba portador do gorro.
  - Morte do Saci dropa item roubado + gorro.
  - Peneira captura o Saci e dropa item + gorro.
  - Dash respeita cooldown e exige gorro.
  - Facão quebra vegetação em área e não quebra blocos fora da tag.
  - Receitas: liga 1+3→4; alto-forno funde nióbio bruto; fornalha comum não.
- **Verificação visual manual** (cliente + screenshots): modelos, animações, render do gorro sobre o capacete, geração de minério.

## 8. Ordem de entrega
1. **Esqueleto:** projeto compila, jogo abre com o mod, GeckoLib e Curios carregados, git iniciado.
2. **Nióbio básico:** minérios, blocos, lingotes, liga, receitas, worldgen (texturas provisórias).
3. **Equipamento:** 10 peças com números, Facão, tag de upgrade (armadura ainda sem 3D).
4. **Saci:** entidade, estados, peneira, gorro (Curios), dash (modelo provisório).
5. **Arte final** via Blockbench MCP: texturas anodizadas, silhuetas próprias de armas/ferramentas, armadura 3D (GeckoLib), Saci modelado e animado, gorro.
6. **Ajuste fino:** frequência do minério, raridade do Saci, balanceamento jogando.

## 9. Critério de pronto
- Todos os GameTests passam.
- Jogo abre sem erros/warnings do mod no log.
- Num mundo novo é possível: achar Nióbio, fazer o set completo de Aço de Nióbio, encontrar um Saci, ser roubado, recuperar o item (matando ou com a peneira) e usar o gorro com o dash.
