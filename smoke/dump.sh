#!/bin/bash
# Prints the signatures the blur work needs from the real game jar.
./gradlew dependencies -Pmc="$1" -q > /dev/null 2>&1
./gradlew compileJava -Pmc="$1" -q > /dev/null 2>&1
find ~/.gradle/caches/fabric-loom .gradle build -name '*.jar' 2>/dev/null | grep -i minecraft | sed 's/^/CANDIDATE /'
for j in $(find ~/.gradle/caches/fabric-loom .gradle -name '*.jar' 2>/dev/null | grep -i minecraft | grep -v sources); do
  if unzip -l "$j" | grep -q 'net/minecraft/client/gui/render/GuiRenderer.class\|net/minecraft/client/renderer/GameRenderer.class'; then jar="$j"; break; fi
done
echo "JAR=$jar"
pick() { unzip -l "$jar" | awk '{print $4}' | grep -E "/($1)\.class$" | sed 's/\.class//; s#/#.#g'; }
for c in $(pick 'GuiRenderer|RenderTarget|TextureTarget|CommandEncoder|GpuDevice|GameRenderer'); do echo "@@@ $c"; javap -p -cp "$jar" "$c" | grep -E 'class|interface|TextureTarget\(|createTexture|copyTextureToTexture|processBlurEffect|mainRenderTarget|getColorTexture|destroyBuffers|createCommandEncoder|void draw\(|void render\(|[Bb]lur'; done
echo "@@@ BLUR"
javap -p -c -cp "$jar" $(pick GameRenderer) | sed -n '/public void processBlurEffect(/,/return$/p'
echo "@@@ DRAW"
javap -p -c -cp "$jar" $(pick GuiRenderer) | grep -E '^  [a-z].*\(|processBlurEffect|getMainRenderTarget|mainRenderTarget'
echo "@@@ RS"
javap -p -cp "$jar" com.mojang.blaze3d.systems.RenderSystem | grep -E 'getDevice|getCommandEncoder'
echo "@@@ FULL"
for c in $(pick 'GpuTexture|CommandEncoder|RenderTarget'); do echo "@@@ $c"; javap -p -cp "$jar" "$c"; done
echo "@@@ RADIUS"
javap -p -c -cp "$jar" $(pick GameRenderer) | grep -E '^  [a-z].*\(|MenuBackgroundBlurriness|GlobalSettingsUniform.update'
