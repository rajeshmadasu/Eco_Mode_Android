#!/bin/bash
set -euo pipefail
work=$(mktemp -d /private/tmp/eco-gource.XXXXXX)
echo "$work"
git ls-tree -r --name-only HEAD | awk '
/^\./ || /^local.properties$/ {next}
{group=1}
/^android-eco-kit\// {group=2}
/^app\// {group=3}
/\/ui\// {group=4}
/\/res\// {group=5}
/^docs\// {group=6}
{print group, $0}' | LC_ALL=C sort | awk '
BEGIN {split("87B5D2 47E9BD 77D8FF C9A4FF FFB873 F6E496",colors)}
{ g=$1; sub(/^[0-9] /,""); sub(/src\/main\/kotlin\/com\/example\/ecomodesample\//,"",$0); sub(/src\/main\/kotlin\/com\/example\/flutter_ecomode\//,"core/",$0); sub(/src\/test\/kotlin\/com\/example\/flutter_ecomode\//,"tests/",$0); sub(/src\/main\//,"",$0);
print (1700000000+36000*(NR-1)) "|Eco Mode|A|/" $0 "|" colors[g] }' > "$work/tour.log"
wc -l "$work/tour.log"
gource -1920x1080 --log-format custom --seconds-per-day 1.2 --auto-skip-seconds 2 --file-idle-time 0 --stop-at-end --hide date,mouse,progress,root,filenames --background-colour 08282E --title "Eco Mode Android   /   Repository tour" --font-size 24 --dir-name-depth 4 --camera-mode overview --output-framerate 30 --output-ppm-stream - "$work/tour.log" | ffmpeg -hide_banner -loglevel warning -f image2pipe -vcodec ppm -framerate 30 -i - -vf "scale=1920:1080,format=yuv420p,fade=in:st=0:d=0.5,tpad=stop_mode=clone:stop_duration=2" -c:v libx264 -preset fast -crf 17 -movflags +faststart -metadata title="Eco Mode Android | Repository tour" -metadata comment="Single Git snapshot, staged by module. Package paths abbreviated." -n Eco-Mode-Gource.mp4
