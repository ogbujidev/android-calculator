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
        d.rectangle([cx-L,cy-w,cx+L,cy+w],fill=fg)
        d.rectangle([cx-w,cy-L,cx+w,cy+L],fill=fg)
    elif kind=='times':
        d.line([cx-48,cy-48,cx+48,cy+48],fill=fg,width=42)
        d.line([cx+48,cy-48,cx-48,cy+48],fill=fg,width=42)
    elif kind=='divide':
        d.rectangle([cx-L,cy-w,cx+L,cy+w],fill=fg)
        d.ellipse([cx-26,cy-94,cx+26,cy-42],fill=fg)
        d.ellipse([cx-26,cy+42,cx+26,cy+94],fill=fg)
    else:
        d.rectangle([cx-L,cy-58,cx+L,cy-14],fill=fg)
        d.rectangle([cx-L,cy+14,cx+L,cy+58],fill=fg)
img.save('icon_master.png')
for dpi,s in {'mdpi':48,'hdpi':72,'xhdpi':96,'xxhdpi':144,'xxxhdpi':192}.items():
    img.resize((s,s),Image.LANCZOS).save(f'res/mipmap-{dpi}/optimux_legacy.png')
print('professional icon done')
