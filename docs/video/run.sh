#!/bin/zsh
export PICO_HOME=~/Library/PICO/sdk
P=com.designmastersolutions.measuretwice; D=emulator-5554; SES=mt-demo-r1054
OUT=$1
act(){ echo "== act $1"; pico-cli interact act --package $P -d $D --text "$1" --action click 2>&1 | grep -E 'tool_status|error' | head -2; sleep ${2:-3}; }
cam(){ echo "== cam $1"; pico-cli capture camera move -d $D --text "$1" 2>&1 | grep -E 'tool_status|error|Error' | head -2; sleep ${2:-3}; }
adb -s $D shell am force-stop $P
cam "reset" 1
pico-cli capture record start -d $D --session $SES -o $OUT -t 240 2>&1 | grep -v '⣿' | tail -3
sleep 2
pico-cli app launch $P -d $D >/dev/null 2>&1; sleep 6
act "Rectangle 46 x 33 cm · 18 x 13 in" 4
act "Left 1 cm" 2
act "Left 1 cm" 2
act "Center" 3
act "Lock" 3
for i in 1 2 3 4 5; do act "Marked" 3; done
act "On the stone 1:1" 6
cam "move forward 2 m" 3
cam "turn left 72 degrees" 4
cam "look down 30 degrees" 5
cam "look up 30 degrees" 3
pico-cli capture record stop --session $SES 2>&1 | grep -v '⣿' | tail -5
echo ": fim"
