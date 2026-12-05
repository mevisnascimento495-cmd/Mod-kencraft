KenCraft — Guia de desenvolvimento e compilação
================================================

Plataforma
- Minecraft: 1.21.1
- NeoForge: 21.1.248
- Java: 21
- Gradle: wrapper do próprio repositório
- Mod ID: kencraft

Estrutura do código
- br.mevis.kencraft: inicialização e coordenação dos registros.
- client: telas, HUD, teclas, renderizadores, modelos e animações.
- data: attachments, codecs e dados persistentes do jogador e da história.
- entity: registros de entidades e implementações de NPCs.
- event: eventos do NeoForge, comandos e regras dos sistemas de jogo.
- item: itens, materiais de armadura e ovos de invocação.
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
- Não altere nomes/campos de Codec nem a ordem dos valores dos StreamCodec sem
  uma migração compatível. Isso pode invalidar dados de mundos existentes.
- Antes de remover uma classe, pesquise todas as referências e eventos inscritos.
- KenCraftScreenV2 é a interface principal aberta pela tecla R.
  A tela antiga KenCraftScreen e o handler JioClientOverride foram removidos;
  a rolagem de Jio já faz parte da aba Jio da interface principal.
- O hook V2 anima a mão principal; o hook legado anima a mão secundária.
  Não volte a registrar ambos para a mesma mão, pois as transformações podem
  se acumular durante RenderHandEvent.
- Os resets da conversa inicial de Onoki custam 10 XP; os serviços da Loja de
  Pontos custam 100 XP. Ambos usam a mesma validação de raça, habilidade existente
  e saldo antes de debitar XP.
- Preserve IDs de registro, nomes de attachments, chaves de dados, comandos,
  diálogos e nomes de recursos para não quebrar mundos e configurações existentes.
- JIO_ANIMATION e KIKAN_ANIMATION são sincronizados durante o combate, mas não são persistidos em disco.
- Onoki usa onokiJinsuikakuRankCStart como baseline opcional. Em saves antigos,
  o contador local da missão é reiniciado porque o formato antigo só guardava o total vitalício.

Este documento descreve a estrutura do código; não substitui testes dentro do jogo.
