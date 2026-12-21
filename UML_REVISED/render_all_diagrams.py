import urllib.request
import re
import os
import time

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
SOURCE_DIR = os.path.join(BASE_DIR, 'source')
OUTPUT_DIR = os.path.join(BASE_DIR, 'rendered')
os.makedirs(OUTPUT_DIR, exist_ok=True)

def render_plantuml_to_png(puml_code, out_path):
    code = puml_code.strip()
    if not code.startswith('@startuml'):
        code = '@startuml\n' + code
    if not code.endswith('@enduml'):
        code = code + '\n@enduml'

    req = urllib.request.Request(
        'https://kroki.io/plantuml/png',
        data=code.encode('utf-8'),
        headers={'Content-Type': 'text/plain; charset=utf-8', 'User-Agent': 'Mozilla/5.0'}
    )
    for attempt in range(3):
        try:
            with urllib.request.urlopen(req, timeout=30) as res:
                img_data = res.read()
            with open(out_path, 'wb') as f:
                f.write(img_data)
            print(f'[OK] Rendered: {os.path.basename(out_path)} ({len(img_data)} bytes)')
            return True
        except Exception as e:
            print(f'[RETRY {attempt+1}] {os.path.basename(out_path)}: {e}')
            time.sleep(2)
    return False

def main():
    print("=== Mulai Render Diagram PlantUML ke PNG ===")
    
    # 1. Use Case Diagram
    p_usecase = os.path.join(SOURCE_DIR, '01_USE_CASE_REVISED.puml')
    if os.path.exists(p_usecase):
        with open(p_usecase, 'r', encoding='utf-8') as f:
            render_plantuml_to_png(f.read(), os.path.join(OUTPUT_DIR, 'use_case_diagram.png'))

    # 2. Class Diagram
    p_class = os.path.join(SOURCE_DIR, '02_CLASS_DIAGRAM_REVISED.puml')
    if os.path.exists(p_class):
        with open(p_class, 'r', encoding='utf-8') as f:
            render_plantuml_to_png(f.read(), os.path.join(OUTPUT_DIR, 'class_diagram.png'))

    # 3. Activity Diagrams
    p_activity = os.path.join(SOURCE_DIR, '03_ACTIVITY_DIAGRAMS_REVISED.puml')
    if os.path.exists(p_activity):
        with open(p_activity, 'r', encoding='utf-8') as f:
            ad_content = f.read()
        ad_names = [
            'activity_01_login_dan_routing.png',
            'activity_02_pendaftaran_akun.png',
            'activity_03_pengelolaan_anggota.png',
            'activity_04_simpanan_mutasi_kas.png',
            'activity_05_pinjaman_dan_agunan.png',
            'activity_06_angsuran_dan_pelunasan.png',
            'activity_07_laporan_dan_export.png',
            'activity_08_lengkapi_data_diri.png'
        ]
        ad_blocks = re.findall(r'@startuml(.*?)@enduml', ad_content, re.DOTALL)
        for i, block in enumerate(ad_blocks):
            filename = ad_names[i] if i < len(ad_names) else f'activity_{i+1:02d}.png'
            render_plantuml_to_png(block, os.path.join(OUTPUT_DIR, filename))

    # 4. Sequence Diagrams
    p_sequence = os.path.join(SOURCE_DIR, '04_SEQUENCE_DIAGRAMS_REVISED.puml')
    if os.path.exists(p_sequence):
        with open(p_sequence, 'r', encoding='utf-8') as f:
            sd_content = f.read()
        sd_names = [
            'sequence_01_login_dan_routing.png',
            'sequence_02_pendaftaran_akun.png',
            'sequence_03_simpanan_dan_kas.png',
            'sequence_04_pinjaman_dan_agunan.png',
            'sequence_05_angsuran_dan_pelunasan.png',
            'sequence_06_laporan_dan_export.png',
            'sequence_07_lengkapi_data_diri.png'
        ]
        sd_blocks = re.findall(r'@startuml(.*?)@enduml', sd_content, re.DOTALL)
        for i, block in enumerate(sd_blocks):
            filename = sd_names[i] if i < len(sd_names) else f'sequence_{i+1:02d}.png'
            render_plantuml_to_png(block, os.path.join(OUTPUT_DIR, filename))

    # 5. ERD
    p_erd = os.path.join(SOURCE_DIR, '05_ERD_REVISED.puml')
    if os.path.exists(p_erd):
        with open(p_erd, 'r', encoding='utf-8') as f:
            render_plantuml_to_png(f.read(), os.path.join(OUTPUT_DIR, 'erd_diagram.png'))

    print("=== Selesai merender semua diagram ===")

if __name__ == '__main__':
    main()
