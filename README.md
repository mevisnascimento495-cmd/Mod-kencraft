# KenCraft

**KenCraft** é um mod de RPG e combate para Minecraft Java 1.21.1, desenvolvido com NeoForge 21.1.248 e Java 21.

O projeto reúne sistemas de progressão, raças, combate e NPCs para um servidor com interpretação de personagens. A interface principal abre pela tecla **R**.

## Sistemas presentes no código

- **Raças e progressão:** Humano, Rinka, Híbrido e Jashin, com atributos, XP mental/físico e limites de evolução.
- **Jio:** energia, técnicas, seleção de habilidade, estados espirituais e animações de combate.
- **Kikan e Kikakogou:** progressão biológica Rinka, consumo de Jinsuikaku, habilidades e estado de evolução.
- **Clãs e talentos:** dados persistentes do personagem, rolagens e bônus associados.
- **ARF e missões:** progressão de classe, tarefas, reputação e eventos relacionados.
- **Linha de Onoki:** escolha de evolução, requisitos, contadores de missão, transformação e serviços de reset.
- **NPCs e mundo:** entidades próprias, interações, estruturas e recursos visuais do mod.
- **Interface e apresentação:** menu principal, HUD, manual, modelos e animações com Player Animation Library e GeckoLib.

A disponibilidade de cada habilidade depende da raça, classe, técnica e progresso do jogador. As validações que alteram progresso ou consomem XP são executadas no servidor.

## Comandos e interface

- **R:** abre o menu principal do KenCraft.
- **F / G:** usar a habilidade Jio equipada / alternar o espaço de habilidade, quando o personagem tem acesso ao Jio.
- **Z / N:** habilidades Kikan, para Rinkas e Híbridos com acesso ao sistema.
- **F / G:** usar a habilidade Jio equipada / alternar o espaço de habilidade.
- **C:** ativar talento, quando disponível para o personagem.
- **X:** alternar o estado Kikakogou, quando desbloqueado.
- **V / B:** ativar o Estado Sujo / iniciar o treinamento espiritual, quando os requisitos forem atendidos.
- **/kencraft npcs:** cria os NPCs básicos de teste descritos pelo comando.

Os requisitos exatos são apresentados pelo próprio menu e pelas mensagens do servidor.

## Compilar

Requisitos: JDK 21 e o Gradle Wrapper incluído no repositório.

~~~bash
./gradlew clean build
~~~

No Windows:

~~~bat
gradlew.bat clean build
~~~

O JAR de produção é gerado em build/libs/.

## Dependências

- Minecraft Java 1.21.1
- NeoForge 21.1.248
- Player Animation Library (PAL) para NeoForge 1.21.1
- GeckoLib para NeoForge 1.21.1

As versões estão registradas em gradle.properties.

## Estrutura e manutenção

Consulte ARCHITECTURE.md para a divisão dos pacotes, contratos de persistência e fluxos que precisam ser preservados, e README_BUILD.txt para detalhes de compilação.

O projeto ainda está em desenvolvimento. O README descreve os sistemas encontrados no código, mas não substitui testes em um servidor real. Antes de publicar uma versão, valide a compilação, entrada de jogadores, persistência, sincronização multiplayer, missões, NPCs e animações.