# KenCraft — Arquitetura do projeto

## Objetivo

Este documento registra a divisão atual de responsabilidades e os pontos de
compatibilidade que devem ser respeitados durante a manutenção. A organização
é conservadora: não altera regras de jogo nem formatos de dados salvos.

## Pacotes

| Pacote | Responsabilidade |
| --- | --- |
| `br.mevis.kencraft` | Inicialização do mod e coordenação dos registros. |
| `client` | Telas, HUD, entrada do jogador, renderização, modelos e animações. |
| `data` | Attachments, codecs e estados persistentes. |
| `entity` | Entidades e NPCs. |
| `event` | Eventos, comandos e regras dos sistemas de jogo. |
| `item` | Itens e seus registros. |
| `menu` | Menus e tipos de menu. |
| `movement` | Movimento do jogador. |
| `world` | Geração e composição de estruturas, posicionamento e loot. |
| `mixin` | Integrações específicas com classes do Minecraft. |

## Interfaces

- `KenCraftScreenV2` é a interface ampliada, com Status, Jio, Kikan e Loja
  de Pontos, e é a tela usada pelo fluxo principal atual.
- `KenCraftScreen` é a implementação anterior. Ela continua no projeto porque
  `JioClientOverride` ainda depende dela. Não remover sem migrar essa integração.
- As telas desenham seus painéis e fundos por código; não se deve presumir que
  exista uma textura de fundo associada a elas.
- `KenCraftGuideScreen` é o manual/guia, separado da interface de status.

## Persistência e compatibilidade

Os dados em `data` usam codecs para salvar e sincronizar estados. Trate como
contratos persistentes:
- IDs e tipos de attachments registrados em `ModAttachments`;
- nomes e tipos dos campos nos codecs;
- ordem e tipos dos valores nos stream codecs;
- IDs de entidades, itens, menus e recursos.

Uma refatoração pode mover métodos e classes, mas não deve renomear chaves
persistidas, mudar a ordem do protocolo ou remover campos sem migração.

## Fluxos de reset de Onoki

Há dois fluxos intencionalmente separados:
- conversa inicial: reset de 10 XP, condicionado ao estado da conversa;
- Loja de Pontos: reset de 100 XP, iniciado pela interface/loja.

Não unificar os handlers sem preservar essas condições e custos. O preço mostrado
na interface e o preço debitado no servidor precisam coincidir.

## Animações em primeira pessoa

Existem implementações V1 e V2. Antes de consolidá-las, comparar em jogo as
mãos afetadas, estados de Jio/Kikan e transformações aplicadas por frame. Remover
uma implementação apenas após confirmar que não há diferença funcional.

## Processo seguro de alteração

1. Pesquisar referências antes de remover ou renomear uma classe.
2. Preservar IDs, comandos, diálogos, recursos e dados salvos.
3. Fazer alterações pequenas e coerentes.
4. Compilar com Java 21 e NeoForge 21.1.248.
5. Testar no jogo os fluxos afetados, especialmente telas, persistência,
   NPCs, animações e progressão.
