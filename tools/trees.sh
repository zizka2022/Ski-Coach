#!/bin/bash
# one picture of the drawn trees: tools/trees.sh [snow]
cd "$(dirname "$0")/.."; ./run.sh T10 "$@"; cd out; python3 -c "
from PIL import Image
a=Image.open('trees_a.png');b=Image.open('trees_b.png');c=Image.open('boughs.png')
w,h=a.size;S=Image.new('RGB',(w+h*2,h*2));S.paste(a,(0,0));S.paste(b,(0,h));S.paste(c.resize((h*2,h*2)),(w,0));S.resize((2000,960)).save('tr.png')"
