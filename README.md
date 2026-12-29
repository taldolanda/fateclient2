# Fate Client (Forge 1.8.9)

Esta versao ainda NAO foi compilada nem testada. Se o build falhar, envie o erro.

## Gerar o .jar
1. Crie um repositorio NOVO no GitHub (ex.: fateclient). Nao misture com o antigo.
2. Envie o CONTEUDO desta pasta arrastando para a pagina de upload.
3. Crie `.github/workflows/build.yml` por Add file > Create new file (mesmo conteudo de antes).
4. Actions > build > Artifacts.
5. Em `.minecraft/mods`, APAGUE o seuclient antigo e coloque `fateclient-1.0.0.jar`.

## Uso
- RShift: menu (abas Mods, Configs, Perfis; busca; categorias; roda do mouse rola).
- HUD Editor: arraste; roda do mouse muda o tamanho; botao direito abre as opcoes.
- Perspective: segure F (configuravel). Comeca desligado.
- Configuracoes ficam em `config/fateclient/`. As do seuclient antigo nao sao importadas.

## OptiFine
Use o OptiFine HD U (1.8.9) como mod: coloque o jar dele em `.minecraft/mods`, junto do Fate.
Nao precisa (nem deve) misturar os arquivos dentro do jar do Fate.
- Tela preta/piscando com Motion Blur: desligue Fast Render e Antialiasing.
- Motion Blur + shaders pode falhar: use um dos dois.
- Crash citando mixin: teste sem o OptiFine para isolar e envie o crash report.
- Zoom do OptiFine usa C e a Perspective usa F: nao conflitam por padrao.

## Desempenho (sem garantia de FPS)
FPS Boost: opcoes de video leves, sem chuva, sem texturas animadas, sem brilho de encantamento.
Culling: nao desenha coisas distantes (nunca jogadores) e limita particulas.
Compare no mesmo lugar, mesmo angulo, VSync desligado.

## Checklist
- [ ] Menu inicial: os botoes abrem e voltam
- [ ] RShift: busca, categorias, ON/OFF, opcoes, reset
- [ ] HUD Editor: arrastar, tamanho; reinicie e confira se salvou
- [ ] Perfis: salve, mude algo, carregue
- [ ] CPS, FPS, Ping (em servidor), Combo, Reach, Keystrokes, Pack Display
- [ ] Sidebar em servidor: numeros, fundo, ocultar
- [ ] Toggle Sprint/Sneak com inventario
- [ ] Crosshair: cores, ponto, contorno; vida e fome normais
- [ ] Motion Blur, Hurt Cam, Damage Tint, Block Overlay, Time Changer
- [ ] Chat: fundo, posicao, copiar (botao direito), limpar
- [ ] Auto Text: uma mensagem por tecla, respeitando o cooldown
- [ ] Perspective: solte a tecla e confira se a camera volta

## Regras de servidor
Alguns servidores restringem Perspective/freelook e macros de texto. Leia as regras antes
de usar online; em caso de duvida, deixe esses dois desligados.
