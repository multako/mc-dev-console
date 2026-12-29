#!/bin/bash
# Starts a local server and a real client, then drives the console with X keyboard events.
export SDL_VIDEO_FORCE_EGL=1 LIBGL_ALWAYS_SOFTWARE=1
mc="$1"; out="$PWD/shots"; mkdir -p "$out" run
printf 'onboardAccessibility:false\npauseOnLostFocus:false\nskipMultiplayerWarning:true\ntutorialStep:none\nguiScale:2\nenableVsync:false\n' > run/options.txt
echo 'eula=true' > run/eula.txt
printf 'online-mode=false\nwhite-list=false\nenforce-whitelist=false\nlevel-type=minecraft\\:flat\nspawn-protection=0\n' > run/server.properties
mkfifo server.in
./gradlew runServer -Pmc="$mc" --args=nogui < server.in > "$out/server.log" 2>&1 &
exec 3> server.in
for i in $(seq 180); do grep -q 'Done (' "$out/server.log" && break; sleep 5; done
./gradlew runClient -Pmc="$mc" --args="--username Tester --width 854 --height 480 --quickPlayMultiplayer localhost:25565" > "$out/client.log" 2>&1 &
for i in $(seq 120); do
  grep -q 'Tester joined the game' "$out/server.log" && break
  grep -qE 'Minecraft Crash Report|BUILD (FAILED|SUCCESSFUL)' "$out/client.log" && break
  sleep 5
done
if ! grep -q 'Tester joined the game' "$out/server.log"; then
  echo "FAIL: the client never joined"
  grep -m1 -A60 -E 'Minecraft Crash Report|Mixin apply|InvalidInjection|What went wrong|Exception in thread' "$out/client.log"
  tail -40 "$out/client.log"
  pkill -f java; exit 1
fi
sleep 30; echo 'op Tester' >&3; sleep 5

shot() {
  sleep 3
  timeout 20 import -window "$win" "$out/$1.png"
  ffmpeg -loglevel error -y -f x11grab -video_size 854x480 -i "$DISPLAY" -frames:v 1 "$out/x-$1.png"
  echo "MEAN $1 window=$(identify -format '%[mean]' "$out/$1.png") x11=$(identify -format '%[mean]' "$out/x-$1.png")"
}
win=$(xdotool search --name Minecraft | head -1); xdotool windowactivate "$win" 2>/dev/null; xdotool windowfocus "$win"
shot 0-ingame
xdotool key grave;                         shot 1-open
xdotool type --delay 150 'con set prefix TEST>'; xdotool key Return; shot 2-config
xdotool type --delay 150 '/ga';            shot 3-suggest
xdotool key Escape; xdotool key grave
xdotool type --delay 150 'time set night'; xdotool key Return; shot 4-command
xdotool type --delay 150 '/tp ~ ~3 ~';     shot 5-tilde
xdotool key Escape; xdotool key grave
xdotool type --delay 150 'con set blurStrength 14'; xdotool key Return
xdotool type --delay 150 'con set backgroundOpacity 0.25'; xdotool key Return
xdotool type --delay 150 'con set borderWidth 0.5'; xdotool key Return
xdotool type --delay 150 'con set blur true'; xdotool key Return; shot 5b-blur
xdotool key Escape; xdotool key e;         shot 6-inventory
xdotool key grave; xdotool type --delay 150 'con set blur true'; xdotool key Return; shot 7-over-inventory
xdotool key Escape;                        shot 8-closed-inventory-remains

cp run/config/devconsole.json "$out/" 2>/dev/null
fail=0
grep -q '"prefix": "TEST>"' "$out/devconsole.json" || { echo "FAIL: typed config command did not take effect"; fail=1; }
grep -qiE 'Mixin apply.*failed|InvalidInjectionException|---- Minecraft Crash Report' "$out/client.log" && { echo "FAIL: crash or mixin error"; fail=1; }
grep -nE 'devconsole|Mixin.*(fail|error)|Exception|Tester' "$out/client.log" | head -40
grep -nE 'Tester|Done' "$out/server.log" | head
echo stop >&3
for f in "$out"/*.png; do n=$(basename "$f" .png); convert "$f" -quality 75 /tmp/s.jpg; echo "SHOT $n $(base64 -w0 /tmp/s.jpg)"; done
grep -A25 -E "BackendCreationException|Minecraft Crash" "$out/client.log" | head -60
exit $fail
