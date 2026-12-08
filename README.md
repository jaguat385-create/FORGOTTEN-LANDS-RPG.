# MKD — Forgotten Lands RPG

Projeto base do mod **MKD** para Minecraft **1.21.1 + NeoForge 21.1.x**, Java 21.

## Mecânicas definidas

- Mochila com quatro compartimentos de 27 espaços (108 espaços no total).
- Peso máximo próprio da mochila: **20 kg**. Treinar força não aumenta esse limite.
- Pesos em quilogramas por unidade para itens vanilla e de outros mods. Itens sem configuração recebem peso padrão; pesos específicos podem ser sobrescritos.
- Peso total de pilhas = peso unitário × quantidade.
- Capacidade física inicial do jogador: 20 kg.
- Cada agachamento válido durante o treino aumenta a capacidade física em 2% do peso carregado naquele momento.
- A velocidade diminui conforme o peso carregado; em 2× a capacidade física treinada, o movimento chega a zero.
- O inventário e a mochila devem compartilhar a contagem de peso na integração final.

## Estado desta entrega

Esta primeira base contém o projeto Gradle/NeoForge e as classes de domínio para cálculo de peso, progressão de força e armazenamento lógico da mochila. **Ainda não é uma versão jogável completa**: faltam conectar esses modelos aos eventos/inventário do Minecraft, salvar os dados no jogador e na mochila, criar a tela/menus, aplicar a penalidade de movimento no jogo, implementar a regra de coleta/drop, o slot de costas e a conversão entre item dropado e mochila colocada no mundo.

Os modelos e texturas finais da mochila também precisam ser adicionados ao diretório de recursos quando estiverem disponíveis.

## Compilar

Requer JDK 21. No terminal, na pasta do projeto:

```bash
./gradlew build
```

No Windows:

```bat
gradlew.bat build
```

O JAR será gerado em `build/libs/`.

## Arquivos externos

- [Skin com pontas vermelhas](https://www.mediafire.com/file/tu1m0f1v5rwslh4/skin_pontas_vermelhas.png/file)
