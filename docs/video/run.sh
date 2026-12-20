#!/bin/zsh
# Records the demo in one pass: ./run.sh <out.mp4>. Prints each step with its second, used for the captions in render.sh.
# The emulator must show bedroom_day: pico-cli emulator config set background bedroom_day
export PICO_HOME=~/Library/PICO/sdk PATH=/opt/homebrew/bin:$PATH # pico-cli breaks on an old node 16 earlier in PATH
P=com.designmastersolutions.measuretwice; D=emulator-5554; SES=mt-demo-$(date +%s) # pico-cli refuses a reused session name
OUT=$1
at(){ printf '%5.1f %s\n' $((EPOCHREALTIME-T0)) "$1"; }
zmodload zsh/datetime
act(){ at "act $1"; pico-cli interact act --package $P -d $D --text "$1" --action click >/dev/null 2>&1; sleep ${2:-1}; }
cam(){ at "cam $1"; pico-cli capture camera move -d $D --text "$1" >/dev/null 2>&1; sleep ${2:-0}; }
note(){ pico-cli interact query --package $P -d $D | grep -oE '"(Pencil mark|Done ·)[^"]*' | head -1; }
# The injected pinch sometimes fires before the emulator moves the gaze: repeat until the note on the stone changes.
pinch(){ local was="$(note)"; for k in 1 2 3 4; do at "pinch $1 $2"; pico-cli emulator input tap --source eye_hand --x $1 --y $2 >/dev/null 2>&1; sleep 1; [[ "$(note)" != "$was" ]] && break; done; at "note: $(note)"; }
adb -s $D shell am force-stop $P; T0=$EPOCHREALTIME; cam reset
pico-cli app launch $P -d $D >/dev/null 2>&1; sleep 6
pico-cli capture record start -d $D --session $SES -o $OUT -t 180 2>&1 | grep -v '⣿' | tail -2
T0=$EPOCHREALTIME
act "Rectangle 45.5 x 29.5 cm · 17.9 x 11.6 in"; act "Left 1 cm"; act "Center"; act "Large rectangle 53 x 38 cm · 21 x 15 in"
act "Lock"; act "On the stone 1:1" 0
cam "move left 4.1 m"; cam "move forward 2.3 m"; cam "look down 35 degrees" 2
# Tap coordinates are the host viewport, not the pixels of the recording: mapped by logging which mark each tap hit.
pinch 0.328 0.444; pinch 0.56 0.447; pinch 0.58 0.355; pinch 0.34 0.355; pinch 0.46 0.345
sleep 4; at end
pico-cli capture record stop --session $SES 2>&1 | grep -v '⣿' | tail -3
