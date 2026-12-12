# KenCraft — Forge

Versão Forge do KenCraft para **Minecraft Java 1.21.1**, **Forge 52.1.20** e **Java 21**.

## Estado atual

A branch parte de uma base Forge cuja compilação anterior foi aprovada no GitHub Actions. Esta branch de conclusão acrescenta verificações de cobertura das fontes e uma ponte de importação dos dados antigos; o build mais recente desta branch ainda não foi validado, porque a última execução do Actions terminou antes de criar qualquer job.

**Importante:** compilação e validação do JAR não substituem testes dentro do Minecraft. A versão ainda precisa de validação funcional em um perfil Forge limpo, no cliente e em servidor dedicado.

## Sistemas incluídos no código migrado

- Dados de personagem, raças, progressão, história, clãs e talentos.
- Jio, estados espirituais, Kikakogou e Kikan.
- Missões, recompensas e sistemas ARF e Onoki.
- NPCs, registros, atributos, renderizadores e ciclos de comportamento.
- HUD, menus, telas, comandos e teclas.
- Geração de estruturas, posicionamento e loot.
- Modelos e animações de entidades com GeckoLib.
- Animações do jogador por keyframes internos do KenCraft.
- Módulo interno KenCraft FTB: Teams (parties, equipes, convites, alianças e chat), Chunks (claims, proteção territorial, force-load e waypoints) e Essentials (homes, TPA, back, spawn, RTP, warps e kits).

A implementação Forge reaproveita os codecs e as chaves de dados originais sempre que possível. Foi adicionada uma ponte de importação para os anexos NeoForge salvos em `neoforge:attachments`, mas a compatibilidade de mundos existentes ainda precisa ser testada com cópias de segurança.

## Módulo interno KenCraft FTB

Os recursos Teams, Chunks e Essentials fazem parte do próprio KenCraft Forge e são inicializados junto com o mod. Eles não criam um segundo mod ID nem exigem que os três JARs oficiais de FTB sejam instalados. A implementação mantém dados persistentes no servidor e oferece comandos próprios.

O workflow Forge valida que as classes centrais dos três módulos estejam presentes no JAR e que o ponto de entrada seja chamado durante a inicialização do KenCraft. O escopo funcional implementado e as lacunas conhecidas estão descritos em `KENCRAFT_FTB_PARITY.md`.

## Animações do jogador — substituição interna da PAL

Não existe uma versão da Player Animation Library que eu possa confirmar como compatível com **Forge 1.21.1 / 52.1.x**. Por isso, esta branch não declara uma biblioteca externa como substituta.

O KenCraft utiliza o adaptador interno `PlayerKeyframeAnimations`, acionado pelo `PlayerModelMixin`. Ele lê os arquivos JSON de locomoção e animações de locomoção e movimentos do personagem que já pertencem ao projeto, aplica keyframes ao modelo vanilla e mantém a lógica específica de técnicas em seus controladores próprios.

O adaptador atual cobre rotação e posição dos ossos vanilla de cabeça, corpo, braços e pernas. Ele não implementa toda a superfície da PAL: recursos avançados como Molang, pivôs personalizados, keyframes de efeitos e mistura coordenada com qualquer outro mod não devem ser presumidos.

GeckoLib continua sendo a dependência para modelos Geo, partes de Kikan e animações de entidades.

## Complemento visual opcional para testes

Há um complemento separado com publicação específica para **Forge 1.21.1**: [CPM + Fresh Animations Compat 1.0.1](https://www.curseforge.com/minecraft/mc-mods/cpm-fresh-animations-compat/files/10019419). Ele é client-side e sincroniza modelos do Customizable Player Models com o pacote Fresh Animations: Player Extension.

Requisitos informados pelo autor: Customizable Player Models 0.6.26 ou superior, Entity Model Features 3.3 ou superior, Entity Texture Features e o pacote de recursos Player Extension. Esse complemento é um efeito visual externo; **não é uma API PAL**, não permite ao KenCraft disparar suas próprias animações por estado de jogo e não deve ser empacotado como dependência obrigatória do mod. A compatibilidade visual com o mixin de animação do KenCraft ainda precisa ser testada.

## Dependências

- Minecraft Java 1.21.1
- Minecraft Forge 52.1.20
- Java 21
- GeckoLib 4.9.5

A PAL não é uma dependência do JAR Forge.

## Compilar

Requisitos: JDK 21 e Gradle 8.8.

```bash
gradle clean build --no-daemon
```

O JAR é gerado em `build/libs/`.

## Estrutura do port

- `src/forge/migrated/java`: cópia de migração das fontes originais, usada pelo build Forge.
- `build/generated/sources/forge/main/java`: fontes convertidas geradas durante a compilação.
- `src/main/resources`: recursos compartilhados.
- `src/forge/resources`: metadados Forge.
- `src/forge/java`: protótipos de migração anteriores; não é o source set ativo do JAR atual.

O Gradle agora verifica se todas as fontes originais possuem uma cópia de migração e se as fontes geradas não mantêm imports do NeoForge.

## Validação ainda necessária no jogo

1. Iniciar o cliente com Forge 52.1.20 e GeckoLib 4.9.5.
2. Criar um mundo novo e verificar os registros, telas, teclas, HUD e comandos.
3. Testar salvamento, saída, reentrada e cópia dos dados ao morrer.
4. Testar NPCs, atributos, IA, recompensas e animações.
5. Testar Jio, Kikan, Kikakogou, talentos, missões e progressão.
6. Iniciar um servidor dedicado e conectar dois clientes.
7. Repetir os testes com um backup de um mundo existente.

Consulte `README_BUILD.txt` e `FORGE_MIGRATION_TRACKER.md` para o processo e o estado detalhado.
