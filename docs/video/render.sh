#!/bin/bash
set -e
FF=~/.local/bin/ffmpeg-full; F=/System/Library/Fonts/Supplemental/Arial.ttf
card(){ $FF -v error -y -f lavfi -i "color=c=0x14161a:s=1080x1080:d=${2}:r=30" -f lavfi -i anullsrc=r=48000:cl=stereo -t ${2} -vf "drawtext=fontfile=$F:textfile=$1.txt:fontcolor=white:fontsize=34:line_spacing=18:x=70:y=(h-text_h)/2,fade=in:0:15,fade=out:st=$(( $2 - 1 )):d=1" -c:v libx264 -pix_fmt yuv420p -c:a aac -shortest $1.mp4; }
card intro 7; card agent 12; card outro 5
cap(){ echo "drawtext=fontfile=$F:textfile=$1.txt:fontcolor=white:fontsize=34:box=1:boxcolor=black@0.7:boxborderw=18:x=(w-text_w)/2:y=h-110:enable='between(t,$2,$3)'"; }
VF="crop=2158:2158:1:0,scale=1080:1080,$(cap c1 1 21),$(cap c2 21 29),$(cap c3 29 36),$(cap c4 36 104),$(cap c5 106 118),setpts='if(lt(T,36),PTS,if(lt(T,104),36/TB+(PTS-36/TB)/2,PTS-34/TB))',fps=30" # the pinch walk plays at 2x, said in its caption
$FF -v error -y -i raw.mp4 -f lavfi -i anullsrc=r=48000:cl=stereo -map 0:v -map 1:a -vf "$VF" -c:v libx264 -crf 20 -pix_fmt yuv420p -c:a aac -shortest body.mp4
printf "file intro.mp4\nfile body.mp4\nfile agent.mp4\nfile outro.mp4\n" > list.txt
$FF -v error -y -f concat -safe 0 -i list.txt -c copy -movflags +faststart demo.mp4
ffprobe -v error -show_entries format=duration -of csv=p=0 demo.mp4
$FF -v error -y -i demo.mp4 -vf "fps=1/5,scale=300:-1,tile=5x5" -frames:v 1 sheet2.jpg
