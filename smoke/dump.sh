#!/bin/bash
# Prints the signatures the blur work needs from the real game jar.
./gradlew dependencies -Pmc="$1" -q > /dev/null 2>&1
jar=$(find ~/.gradle/caches/fabric-loom .gradle/loom-cache -name '*.jar' 2>/dev/null | grep -E 'minecraft-merged|minecraft-client' | grep -v sources | head -1)
echo "JAR=$jar"
unzip -l "$jar" | grep -oE '(net/minecraft/client/(gui/render|renderer)/(GuiRenderer|GameRenderer|PostChain)|com/mojang/(renderpearl/api|blaze3d)/[A-Za-z/]*(CommandEncoder|GpuTexture|RenderTarget|MainTarget))\.class' | sort -u | tee /tmp/classes
for c in $(sed 's/\.class//; s#/#.#g' /tmp/classes); do echo "@@@ $c"; javap -p -cp "$jar" "$c"; done
echo "@@@ CALLS"
javap -p -c -cp "$jar" net.minecraft.client.gui.render.GuiRenderer | grep -E '^  [a-zA-Z].*\(|[Bb]lur|processBlurEffect|executeDrawRange|submitBlit|createRenderPass' 
