KenCraft — reconstrução oficial para Forge
============================================

Plataforma-alvo
- Minecraft Java: 1.21.1
- Minecraft Forge: 52.1.0
- Java: 21
- Gradle: 8.8
- Mod ID: kencraft

Estratégia
- A implementação Forge fica em src/forge/java.
- Os recursos originais em src/main/resources são reutilizados.
- O código NeoForge original em src/main/java permanece como referência de comportamento e não faz parte da compilação Forge atual.
- Cada sistema deve ser reimplementado com APIs Forge, mantendo IDs de registro, chaves de dados, comandos e conteúdo sempre que possível.

Etapa implementada nesta branch
- Registro Forge das quatro variantes Rinka.
- Registro Forge do Investigador ARF.
- Registro de ovos de invocação e inclusão na aba de ovos.
- Atributos e renderizadores para a família migrada.
- IA de combate e alvo entre Rinkas e Investigadores.

Próximas áreas
- Demais NPCs, seus atributos, IA, recompensas e renderizadores.
- Itens, armaduras, receitas, menus e telas.
- Dados persistentes do jogador, sincronização e migração de dados.
- Sistemas Jio, Kikakogou, Kikan, talentos, espiritualidade e dash.
- HUD, teclas, animações de corpo inteiro e hooks de primeira pessoa.
- Modelos GeckoLib, camadas de Kikan e animações de todos os NPCs.
- Estruturas, posicionamento, loot e regras de geração.
- Comandos, missões, diálogos e integrações de eventos.

Animações
- GeckoLib está configurada como dependência Forge.
- A biblioteca PAL 1.1.6+mc.1.21.1 continua sendo o alvo do sistema de animações do jogador, mas a documentação oficial consultada não apresenta um artefato Forge 1.21.1. A integração Forge precisa ser implementada/adaptada e validada antes de reativar essas animações.

Cuidados
- Preservar IDs e nomes de registro existentes para evitar incompatibilidade com mundos.
- Não remover campos de Codec, attachments ou chaves NBT sem migração de dados.
- Não declarar a reconstrução completa até os testes de cliente, servidor dedicado e execução no launcher serem concluídos.
