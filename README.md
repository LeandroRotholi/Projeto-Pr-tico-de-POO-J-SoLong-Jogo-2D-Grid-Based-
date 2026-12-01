# J-SoLong

Jogo 2D em grade (*grid-based*) feito em **Java puro** (Swing/AWT) para o Projeto Prático de POO.
O personagem precisa **coletar todos os itens** do mapa e depois **chegar à saída**, sem atravessar paredes.

Os gráficos são **pixel art monocromática**: cada sprite é uma matriz `int[][]` (1 = pixel aceso, 0 = apagado)
desenhada com `Graphics2D`. Não há imagens externas.

![Jogo em andamento](docs/tela_meio.png)

## Requisitos

- JDK 17 ou superior (usa `switch` com seta e `Path.of`)
- Nenhuma biblioteca externa

## Compilar e executar

Na pasta raiz do projeto:

```bash
# compilar (gera a pasta out/)
javac -encoding UTF-8 -d out -sourcepath src src/jsolong/Main.java src/jsolong/TesteMapas.java

# jogar (Mapas Aleatórios)
java -cp out jsolong.Main # ou aperte "RUN" no arquivo "Main.java"

# jogar um mapa específico
java -cp out jsolong.Main mapas/validos/mapa2.ber

# rodar os testes de parsing e de regras do jogo
java -cp out jsolong.TesteMapas
```

Os comandos são os mesmos no Windows (PowerShell/CMD), Linux e macOS.

## Controles

| Tecla | Ação |
|-------|------|
| Setas ou W A S D | Mover o personagem |
| ESC ou botão fechar | Encerrar o jogo |

O contador de passos aparece no placar da janela e também no terminal.

## Regras

- O mapa é um arquivo `.ber` retangular, cercado por paredes.
- Símbolos: `1` parede, `0` espaço vazio, `P` posição inicial, `C` coletável, `E` saída.
- Precisa ter exatamente 1 `P`, exatamente 1 `E` e pelo menos 1 `C`.
- Deve existir um caminho do `P` até todos os `C` e até o `E` (validado com Flood Fill).
- A saída só abre depois de coletar **todos** os itens. A vitória acontece ao tocar nela aberta.

Exemplo (`mapas/validos/mapa2.ber`):

```
1111111111
1P0000C001
1011101101
10C0001001
1011101E01
1000C00001
1111111111
```

## Estrutura do projeto

```
J-SoLong/
├── README.md
├── .gitignore
├── docs/                    # documentação (Word) e capturas de tela
├── mapas/
│   ├── validos/             # mapa1, mapa2, mapa3
│   └── invalidos/           # sem_saida, sem_caminho, sem_parede_externa, ...
└── src/jsolong/
    ├── Main.java            # ponto de entrada
    ├── TesteMapas.java      # testes sem bibliotecas externas
    ├── model/               # regras do jogo (sem nada de interface gráfica)
    │   ├── ElementoMapa.java        (abstrata)
    │   ├── Parede / Vazio / Coletavel / Saida / Jogador
    │   ├── Mapa.java
    │   ├── LeitorMapa.java          (parsing + validação + Flood Fill)
    │   ├── MapaInvalidoException.java
    │   ├── Direcao.java
    │   └── JogoCore.java            (estado: passos, itens, vitória)
    └── view/                # janela, desenho e teclado
        ├── Sprites.java             (matrizes int[][])
        ├── PainelJogo.java          (Graphics2D)
        └── RenderizadorGUI.java     (JFrame + eventos de teclado)
```

## Diagrama de classes (UML simplificado)

```mermaid
classDiagram
    class ElementoMapa {
        <<abstract>>
        -int x
        -int y
        +getIdSprite()* String
        +getSimbolo()* char
        +bloqueiaPassagem() boolean
        +aoEntrar(JogoCore)
    }
    class Parede
    class Vazio
    class Coletavel {
        +aoColetar()
    }
    class Saida {
        +tentarEscapar() boolean
    }
    class Jogador
    class Mapa {
        -ElementoMapa[][] grade
        +getElemento(x, y)
        +dentroDosLimites(x, y)
    }
    class LeitorMapa {
        +carregar(caminho)$ Mapa
    }
    class JogoCore {
        -int movimentos
        -int coletaveisRestantes
        +mover(Direcao) boolean
    }
    class RenderizadorGUI
    class PainelJogo
    class Sprites {
        +get(id)$ int[][]
    }

    ElementoMapa <|-- Parede
    ElementoMapa <|-- Vazio
    ElementoMapa <|-- Coletavel
    ElementoMapa <|-- Saida
    ElementoMapa <|-- Jogador
    Mapa o-- ElementoMapa
    LeitorMapa ..> Mapa : cria
    JogoCore --> Mapa
    RenderizadorGUI --> JogoCore
    RenderizadorGUI --> PainelJogo
    PainelJogo --> Sprites
    PainelJogo ..> JogoCore : lê o estado
```

## Padrão MVC

- **Model** (`jsolong.model`): regras, mapa, leitura de arquivo e validações. Não importa nada de `javax.swing`.
- **View** (`PainelJogo`, `Sprites`): só lê o estado do modelo e desenha.
- **Controller** (`RenderizadorGUI`): converte teclas em chamadas a `JogoCore.mover(...)`.

## Conceitos de POO aplicados

- **Polimorfismo / herança:** todo elemento herda de `ElementoMapa`; o `JogoCore` chama `aoEntrar()` e cada
  classe reage do seu jeito (o `Coletavel` some, a `Saida` testa a vitória).
- **Encapsulamento:** a matriz do mapa é privada e as alterações usam métodos de acesso restrito ao pacote `model`.
- **Tratamento de exceções:** `MapaInvalidoException` carrega mensagens claras para cada erro de mapa.

## Ideias para evoluir (bônus)

- Inimigos que patrulham o mapa e derrotam o jogador ao colidir.
- Animação de sprites (dois quadros por personagem trocando com um `javax.swing.Timer`).
