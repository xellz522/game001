from PIL import Image, ImageDraw
import os

src = Image.open(r'E:\androidproject\qimosheji\icon_src.png').convert('RGBA')
w, h = src.size

# 去掉四角的白底，找到卡片主体范围
px = src.load()
minx, miny, maxx, maxy = w, h, -1, -1
for y in range(h):
    for x in range(w):
        r, g, b, a = px[x, y]
        if a > 10 and not (r > 246 and g > 246 and b > 246):
            if x < minx: minx = x
            if y < miny: miny = y
            if x > maxx: maxx = x
            if y > maxy: maxy = y
print('bbox', minx, miny, maxx, maxy)
card = src.crop((minx, miny, maxx + 1, maxy + 1))
print('card size', card.size)

# 方形化：居中补成正方形
cw, ch = card.size
side = max(cw, ch)
sq = Image.new('RGBA', (side, side), (0, 0, 0, 0))
sq.paste(card, ((side - cw) // 2, (side - ch) // 2))

def rounded(img, radius_ratio=0.2):
    s = img.size[0]
    mask = Image.new('L', (s, s), 0)
    d = ImageDraw.Draw(mask)
    r = int(s * radius_ratio)
    d.rounded_rectangle([0, 0, s - 1, s - 1], radius=r, fill=255)
    out = Image.new('RGBA', (s, s), (0, 0, 0, 0))
    out.paste(img, (0, 0), mask)
    return out

base = rounded(sq)

res = r'E:\androidproject\qimosheji\app\src\main\res'
for dens, size in [('mdpi', 48), ('hdpi', 72), ('xhdpi', 96), ('xxhdpi', 144), ('xxxhdpi', 192)]:
    d = os.path.join(res, 'mipmap-' + dens)
    os.makedirs(d, exist_ok=True)
    base.resize((size, size), Image.LANCZOS).save(os.path.join(d, 'ic_launcher.png'))

# 自适应图标前景：432x432 透明画布，内容缩到安全区（约 60%）
fg = Image.new('RGBA', (432, 432), (0, 0, 0, 0))
inner = base.resize((272, 272), Image.LANCZOS)
# 前景整体略微超出安全区会让图标在圆形遮罩下更饱满，这里用 272
fg.paste(inner, ((432 - 272) // 2, (432 - 272) // 2), inner)
fg.save(os.path.join(res, 'drawable', 'ic_launcher_foreground.png'))

# 预览
base.resize((512, 512), Image.LANCZOS).save(r'E:\androidproject\qimosheji\icon_preview.png')
print('ok')
