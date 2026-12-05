# KenCraft — Arquitetura do projeto

## Objetivo

Este documento registra a divisão de responsabilidades e os pontos de
compatibilidade que devem ser respeitados durante a manutenção. As refatorações
de organização não devem alterar regras de jogo nem formatos de dados salvos.

## Pacotes

| Pacote | Responsabilidade |
| --- | --- |
| `br.mevis.kencraft` | Inicialização do mod e coordenação dos registros. |
| `client` | Telas, HUD, entrada do jogador, renderização, modelos e animações. |
| `data` | Attachments, codecs e estados persistentes. |
| `entity` | Entidades, registros de tipos e NPCs. |
| `event` | Eventos, comandos e regras dos sistemas de jogo. |
| `item` | Itens e seus registros. |
| `menu` | Menus e tipos de menu. |
| `movement` | Movimento do jogador. |
| `world` | Geração e composição de estruturas, posicionamento e loot. |
| `mixin` | Integrações específicas com classes do Minecraft. |

## Interfaces

- `KenCraftScreenV2` é a interface principal atual, com Status, Jio, Kikan e
  Loja de Pontos. É aberta pelo fluxo principal do cliente.
- A tela antiga `KenCraftScreen` e o handler `JioClientOverride` foram removidos:
  a rolagem de Técnica Jio já é oferecida diretamente na aba Jio da interface V2.
- As telas desenham seus painéis e fundos por código; não se deve presumir que
  exista uma textura de fundo associada a elas.
- `KenCraftGuideScreen` é o manual/guia, separado da interface de status.

## Entidades e registros

- `KenCraftEntities` contém somente os registros dos tipos de entidade.
- `HomareEntity` contém o comportamento compartilhado pelos NPCs Shin e Kaori.
- Os IDs registrados devem permanecer estáveis para preservar entidades e ovos
  de invocação existentes.

## Persistência e compatibilidade

Os dados em `data` usam codecs para salvar e sincronizar estados. Trate como
contratos persistentes:
- IDs e tipos de attachments registrados em `ModAttachments`;
- nomes e tipos dos campos nos codecs;
- ordem e tipos dos valores nos stream codecs;
- IDs de entidades, itens, menus e recursos.

Os codecs de `PlayerData` e `StoryProgress` aceitam campos opcionais para
compatibilidade com saves anteriores. O baseline `onokiJinsuikakuRankCStart` é
opcional e migra missões antigas sem apagar o contador vitalício do jogador.
Em saves antigos, o contador local da missão é reiniciado, pois a versão anterior
armazenava apenas o total vitalício e não distinguia os consumos pré-missão.
Não renomeie chaves nem altere a ordem dos valores sincronizados sem migração.

## Fluxos de reset de Onoki

Há dois fluxos intencionalmente separados:
- conversa inicial: reset de 10 XP, condicionado ao estado da conversa;
- Loja de Pontos: reset de 100 XP, iniciado pela interface/loja.

Não unificar os handlers sem preservar essas condições e custos. O preço mostrado
na interface e o preço debitado no servidor precisam coincidir.

## Animações em primeira pessoa

- `PlayerAnimationFirstPersonHooksV2` controla a mão principal.
- `PlayerAnimationFirstPersonHooks` mantém a animação legada da mão secundária.
- Os handlers não devem processar a mesma mão, pois as transformações de pose
  poderiam se acumular no mesmo evento de renderização.

## Dados transitórios e animações

- `JIO_ANIMATION` e `KIKAN_ANIMATION` são estados transitórios de combate:
  sincronizam com clientes que acompanham a entidade, mas não são persistidos no
  save do jogador. Reiniciar o mundo não deve reproduzir uma animação antiga.
- `PLAYER_DATA`, `STORY_PROGRESS` e os estados de progressão permanecem
  persistentes e sincronizados conforme seus contratos registrados.

## Processo seguro de alteração

1. Pesquisar referências antes de remover ou renomear uma classe.
2. Preservar IDs, comandos, diálogos, recursos e dados salvos.
3. Fazer alterações pequenas e coerentes.
4. Compilar com Java 21 e NeoForge 21.1.248.
5. Testar no jogo os fluxos afetados, especialmente telas, persistência,
   NPCs, animações e progressão.
