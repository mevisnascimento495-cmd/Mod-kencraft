# KenCraft

Versão oficial do KenCraft para **Minecraft Java 1.21.1 + Minecraft Forge 52.1.0**.

Esta branch é a reconstrução oficial do projeto para Forge, desenvolvida pelo criador do KenCraft. Não é uma versão comunitária nem um port não oficial.

## Estado da reconstrução

A primeira etapa recompõe a família Rinka e seu núcleo de registro no Forge:
- Rinka comum;
- Rinka Rank C;
- Rinka Hungry;
- Rinka Rank B — Akira;
- NPC Investigador da ARF;
- ovos de invocação registrados e adicionados à aba de ovos;
- atributos e renderizadores registrados.

As texturas e modelos de item existentes são reutilizados. Os modelos especiais das Kikans, HUD, menus, dados de jogador, poderes, estruturas, recompensas, comandos e animações de jogador ainda precisam ser migrados e testados antes de esta branch ser considerada uma versão jogável completa.

## Compilação

Requer JDK 21 e Gradle 8.8.

```bash
gradle clean build
```

O JAR fica em `build/libs/`.

## Compatibilidade de animações

GeckoLib está configurada para a futura migração dos modelos e animações de entidades. A integração PAL para animações de jogador ainda necessita de uma camada compatível com Forge 1.21.1; ela não é considerada concluída nesta etapa.
