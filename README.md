# KenCraft

Versão oficial do KenCraft para **Minecraft Java 1.21.1 + Minecraft Forge 52.1.0**.

Esta branch é a reconstrução oficial do projeto para Forge, desenvolvida pelo criador do KenCraft. Não é uma versão comunitária nem um port não oficial.

## Estado da reconstrução Forge

A branch já recompõe os seguintes NPCs e registros básicos:

- Rinka comum;
- Rinka Rank C;
- Rinka Hungry;
- Rinka Rank B — Akira;
- Rishin;
- Investigador da ARF;
- Espírito Interior.

O bloco atual inclui registro de entidades, atributos, renderizadores, texturas e ovos de invocação. O Espírito Interior seleciona a textura correspondente à dimensão de treinamento.

A compilação e a validação estrutural do JAR passaram para o bloco Rinka + Rishin. O bloco do Espírito Interior está em validação separada. A compilação automática não substitui o teste de carregamento dentro do Zalith Launcher.

## Sistemas ainda pendentes

Esta branch ainda **não é uma versão jogável completa**. Ainda precisam ser migrados e testados: dados e progressão do jogador, raças e clãs, sistema de Jio, Kikans e suas animações, HUD, menus, itens e receitas, missões e recompensas, comandos, estruturas e demais NPCs.

## Bibliotecas e animações

GeckoLib está configurada para a futura migração dos modelos e animações de entidades. PAL não foi removida do plano de trabalho; as animações do jogador ainda não foram integradas nesta branch. Player Animator também não foi ativado, pois a compatibilidade real com Forge 52.1.0 precisa ser confirmada antes de trocar a biblioteca.

## Compilação

Requer JDK 21 e Gradle 8.8.

```bash
gradle clean build
```

O JAR fica em `build/libs/`.
