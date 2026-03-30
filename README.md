# Hades-like Roguelike (Java)

Protótipo de jogo roguelike em Java (Swing), inspirado no ritmo de combate de **Hades**:

- movimentação rápida em arena,
- dash com invulnerabilidade curta,
- tiros para eliminar inimigos,
- progressão por waves,
- escolha de **boons** entre rounds.

## Como rodar

```bash
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
java -cp out com.jogogpt.hadeslike.Main
```

## Controles

- `WASD`: mover
- `Espaço`: dash
- `Clique do mouse`: atirar
- `1 / 2 / 3`: escolher boon entre waves

## Estrutura

- `Main`: inicia a janela
- `GamePanel`: loop principal, colisões, HUD, boons e waves
- `Player`, `Enemy`, `Projectile`: entidades do jogo
