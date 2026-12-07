KenCraft — Guia de compilação Forge
===================================

Alvo
- Minecraft Java: 1.21.1
- Minecraft Forge: 52.1.20
- Java: 21
- Gradle: 8.8
- Mod ID: kencraft
- GeckoLib: 4.9.5

Compilação
1. Instale JDK 21.
2. O build executa verifyForgeMigrationSources antes da compilação: confere as cópias das fontes e imports restantes do NeoForge.
3. Na raiz do projeto, execute:
   gradle clean build --no-daemon
4. O JAR fica em build/libs/.

O workflow .github/workflows/build-forge.yml executa a mesma compilação e valida o JAR.

Fontes
- src/forge/migrated/java contém as fontes migradas usadas no build.
- O Gradle gera fontes convertidas em build/generated/sources/forge/main/java.
- src/main/java é a referência da implementação NeoForge original.
- src/forge/java contém um protótipo anterior e não integra o source set ativo.
- src/main/resources contém os recursos compartilhados.
- src/forge/resources contém META-INF/mods.toml.

Animações
- GeckoLib continua responsável pelas entidades Geo, partes de Kikan e modelos animados.
- As animações do jogador usam PlayerKeyframeAnimations, uma implementação interna Forge que lê os JSON de keyframes do KenCraft.
- O JAR Forge não depende da PAL.
- O adaptador próprio atende as animações atuais de locomoção e animação do jogador baseadas em posição/rotação. Recursos específicos da PAL — como Molang, pivôs customizados, keyframes de efeitos e blending interoperável — não estão prometidos.

Persistência
- Os codecs e identificadores de dados devem permanecer estáveis.
- A ponte Forge lê `neoforge:attachments` dos saves NeoForge e importa os registros KenCraft pelos mesmos codecs.
- Dados já presentes na capability Forge têm prioridade; a migração não os sobrescreve.
- O teste com um backup real de mundo NeoForge continua obrigatório.
- Não alterar chaves salvas ou a ordem dos dados sincronizados sem migração compatível.
- Testar cópias de mundo em separado; não usar o único save como teste de migração.
- Testar login, logout, morte, respawn e multiplayer antes de publicar.

Checklist de teste manual
- Inicialização em perfil Forge limpo.
- Carregamento do menu principal, HUD e telas.
- Registros de itens e entidades.
- NPCs: spawn, atributos, IA, animações e recompensas.
- Jio, Kikakogou, Kikan, espiritualidade e talentos.
- Missões ARF/Onoki, comandos e progressão.
- Estruturas, posicionamento e loot.
- Salvar/recarregar mundo e dados do jogador.
- Servidor dedicado com dois clientes.

A validação CI prova a compilação e a estrutura do JAR; não prova esses testes funcionais.
