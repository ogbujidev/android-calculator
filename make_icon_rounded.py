from PIL import Image, ImageDraw
S=864
img=Image.new('RGB',(S,S),(255,255,255))
d=ImageDraw.Draw(img,'RGBA')
cells=[(238,238,(255,243,224),(245,124,0),'plus'),(626,238,(232,238,255),(26,35,126),'times'),(238,626,(232,245,233),(0,121,107),'divide'),(626,626,(255,235,238),(198,40,40),'equal')]
for cx,cy,bg,fg,kind in cells:
    d.ellipse([cx-158,cy-150,cx+158,cy+166],fill=(0,0,0,18))
    d.ellipse([cx-158,cy-158,cx+158,cy+158],fill=bg+(255,))
    w=22; L=62
    if kind=='plus':
        d.rounded_rectangle([cx-L,cy-w,cx+L,cy+w],radius=w,fill=fg)
        d.rounded_rectangle([cx-w,cy-L,cx+w,cy+L],radius=w,fill=fg)
    elif kind=='times':
        d.line([cx-48,cy-48,cx+48,cy+48],fill=fg,width=42)
        d.line([cx+48,cy-48,cx-48,cy+48],fill=fg,width=42)
        for x,y in [(cx-48,cy-48),(cx+48,cy+48),(cx+48,cy-48),(cx-48,cy+48)]:
            d.ellipse([x-21,y-21,x+21,y+21],fill=fg)
    elif kind=='divide':
        d.rounded_rectangle([cx-L,cy-w,cx+L,cy+w],radius=w,fill=fg)
        d.ellipse([cx-24,cy-88,cx+24,cy-40],fill=fg)
        d.ellipse([cx-24,cy+40,cx+24,cy+88],fill=fg)
    else:
        d.rounded_rectangle([cx-L,cy-58,cx+L,cy-14],radius=22,fill=fg)
        d.rounded_rectangle([cx-L,cy+14,cx+L,cy+58],radius=22,fill=fg)
img.save('icon_master.png')
for dpi,s in {'mdpi':48,'hdpi':72,'xhdpi':96,'xxhdpi':144,'xxxhdpi':192}.items():
    img.resize((s,s),Image.LANCZOS).save(f'res/mipmap-{dpi}/optimux_legacy.png')
print('professional icon done')
