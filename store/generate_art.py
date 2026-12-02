from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import cairosvg, io, math
root=Path(__file__).resolve().parents[1];assets=root/'app/src/main/assets';out=root/'store'
def font(n,bold=True):
    try:return ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf' if bold else '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',n)
    except OSError:return ImageFont.load_default()
def base(w,h):
    img=Image.new('RGB',(w,h));p=img.load()
    for y in range(h):
      for x in range(w):
        d=min(1,math.hypot((x-w*.47)/(w*.78),(y-h*.38)/(h*.8)));t=(1-d)**1.4;p[x,y]=(int(3+14*t),int(29+98*t),int(22+37*t))
    return img.convert('RGBA')
def svg(name,w,h):return Image.open(io.BytesIO(cairosvg.svg2png(url=str(assets/name),output_width=w,output_height=h))).convert('RGBA')
# square icon with original stylized coin stack, recognizable at small size
im=base(512,512);d=ImageDraw.Draw(im);d.ellipse((71,60,441,430),fill='#104d35',outline='#6cac58',width=6);d.ellipse((100,89,412,401),fill='#b66b0d',outline='#fbd45b',width=10);d.ellipse((114,100,398,386),fill='#ffcf48',outline='#fff29c',width=7);d.ellipse((139,125,373,361),outline='#d68e12',width=6);d.text((256,238),'$',font=font(191),fill='#98600b',anchor='mm',stroke_width=2,stroke_fill='#ffe184');d.rounded_rectangle((106,376,406,449),radius=28,fill='#10412c',outline='#ffe47a',width=4);d.text((256,412),'CASH RUSH',font=font(35),fill='#fff0a0',anchor='mm');im.convert('RGB').save(out/'app-icon-512.png')
im=base(1024,500);d=ImageDraw.Draw(im);d.rounded_rectangle((20,20,1004,480),radius=26,outline='#327d4c',width=3);im.alpha_composite(svg('logo.svg',535,303),(35,37));im.alpha_composite(svg('coins.svg',430,295),(575,104));d.text((58,375),'COUNT FAST. THINK SMART.',font=font(26),fill='#ffde68');d.text((58,417),'Classic • Time Rush • Cashier',font=font(19,False),fill='#d5e8cf');d.text((960,450),'VIRTUAL MONEY PUZZLE',font=font(15),fill='#d5e8cf',anchor='ra');im.convert('RGB').save(out/'feature-graphic-1024x500.png')
