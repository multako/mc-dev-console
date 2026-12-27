#!/bin/bash
# Prints the signatures the blur work needs from the real game jar.
./gradlew dependencies -Pmc="$1" -q > /dev/null 2>&1
./gradlew compileJava -Pmc="$1" -q > /dev/null 2>&1
jar=$(find ~/.gradle/caches/fabric-loom .gradle build -name '*.jar' 2>/dev/null | grep -E 'minecraft-(merged|clientOnly|client)' | grep -vE 'sources|intermediary' | grep -F -- "$1" | grep -E 'mojang|deobf' | head -1)
echo "JAR=$jar"
pick() { unzip -l "$jar" | awk '{print $4}' | grep -E "/($1)\.class$" | sed 's/\.class//; s#/#.#g'; }
for c in $(pick 'GuiRenderer|RenderTarget|TextureTarget|CommandEncoder|GpuDevice|GameRenderer'); do echo "@@@ $c"; javap -p -cp "$jar" "$c" | grep -E 'class|interface|TextureTarget\(|createTexture|copyTextureToTexture|processBlurEffect|mainRenderTarget|getColorTexture|destroyBuffers|createCommandEncoder|void draw\(|void render\(|[Bb]lur'; done
echo "@@@ BLUR"
javap -p -c -cp "$jar" $(pick GameRenderer) | sed -n '/public void processBlurEffect(/,/return$/p'
echo "@@@ DRAW"
javap -p -c -cp "$jar" $(pick GuiRenderer) | grep -E '^  [a-z].*\(|processBlurEffect|getMainRenderTarget|mainRenderTarget'
echo "@@@ RS"
javap -p -cp "$jar" com.mojang.blaze3d.systems.RenderSystem | grep -E 'getDevice|getCommandEncoder'
