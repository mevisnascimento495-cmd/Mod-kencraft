KenCraft — Guia de desenvolvimento e compilação
================================================

Plataforma
- Minecraft: 1.21.1
- NeoForge: 21.1.248
- Java: 21
- Gradle: wrapper do próprio repositório
- Mod ID: kencraft

Estrutura do código
- br.mevis.kencraft: inicialização e registro central do mod.
- client: telas, HUD, teclas, renderizadores, modelos e animações.
- data: attachments e dados persistentes do jogador, raça, clã, talentos,
  estado espiritual e progresso de história.
- entity: entidades e NPCs.
- event: eventos do NeoForge, comandos e regras dos sistemas de jogo.
- item: itens e registro de itens.
- menu: menus de inventário.
- movement: sistemas de movimentação.
- world: geração, posicionamento, decoração e loot de estruturas.
- mixin: integrações pontuais com classes do Minecraft.

Compilação
1. Instale um JDK 21.
2. Na raiz do projeto, execute:
   ./gradlew clean build
   No Windows: gradlew.bat clean build
3. O JAR compilado fica em:
   build/libs/

No Android, a compilação pode ser feita pelo GitHub Actions; consulte
.github/workflows/build-kencraft.yml e baixe o artefato da execução concluída.

Cuidados de manutenção
- Não altere a ordem/campos dos Codec e StreamCodec de dados persistentes sem
  uma migração compatível. Isso pode invalidar dados de mundos existentes.
- Antes de remover uma classe, pesquise todas as referências e eventos inscritos.
- KenCraftScreen é uma tela legada ainda referenciada por JioClientOverride.
  KenCraftScreenV2 é a interface ampliada aberta pelo fluxo principal atual.
  Mantenha ambas até migrar e validar a dependência legada.
- Os hooks de animação em primeira pessoa V1/V2 precisam ser comparados em jogo
  antes de remover qualquer um; não presumir que são intercambiáveis.
- Os resets da conversa inicial de Onoki e da Loja de Pontos são fluxos distintos.
  A conversa inicial mantém custo próprio; a loja deve permanecer consistente
  com os valores exibidos na interface.
- Preserve IDs de registro, nomes de attachments, chaves de dados, comandos,
  diálogos e nomes de recursos para não quebrar mundos e configurações existentes.

Este documento descreve a estrutura do código; não substitui testes dentro do jogo.
