import os
import re
import sqlite3
import zipfile

WORKSPACE = r"c:\Users\kbwoo\Antigravity_Workspace\성경찬송"
APK_PATH = os.path.join(WORKSPACE, "ref", "l-9-0-140724.apk")
OUT_ASSETS = os.path.join(WORKSPACE, "app", "src", "main", "assets")
OUT_DB = os.path.join(OUT_ASSETS, "bible_hymn.db")
TEMP_DIR = os.path.join(WORKSPACE, "scripts", "_tmp")

CHOSUNG_LIST = [
    'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ',
    'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
]

# Standard Korean 66-book short abbreviations
SHORT_NAMES_KR = [
    # Old Testament (39)
    "창", "출", "레", "민", "신", "수", "삿", "룻", "삼상", "삼하",
    "왕상", "왕하", "대상", "대하", "스", "느", "에", "욥", "시", "잠",
    "전", "아", "사", "렘", "애", "겔", "단", "호", "욜", "암",
    "옵", "욘", "미", "나", "합", "습", "학", "슥", "말",
    # New Testament (27)
    "마", "막", "눅", "요", "행", "롬", "고전", "고후", "갈", "엡",
    "빌", "골", "살전", "살후", "딤전", "딤후", "딛", "몬", "히", "약",
    "벧전", "벧후", "요일", "요이", "요삼", "유", "계"
]

def to_chosung(text: str) -> str:
    res = []
    for ch in text:
        code = ord(ch)
        if 0xAC00 <= code <= 0xD7A3:
            res.append(CHOSUNG_LIST[(code - 0xAC00) // 588])
        elif not ch.isspace():
            res.append(ch.lower())
    return "".join(res)

def clean_html_text(text: str) -> str:
    if not text:
        return ""
    text = text.replace("<br>", "\n").replace("<br/>", "\n").replace("<BR>", "\n")
    text = re.sub(r"<[^>]+>", "", text)
    lines = [line.strip() for line in text.splitlines()]
    return "\n".join(lines).strip()

def main():
    os.makedirs(OUT_ASSETS, exist_ok=True)
    os.makedirs(TEMP_DIR, exist_ok=True)

    main_db_path = os.path.join(TEMP_DIR, "main.db")
    dict_db_path = os.path.join(TEMP_DIR, "BibleDictionary.db")

    print("Extracting DBs from APK...")
    with zipfile.ZipFile(APK_PATH, "r") as z:
        with z.open("assets/main.db") as src, open(main_db_path, "wb") as dst:
            dst.write(src.read())
        with z.open("assets/BibleDictionary.db") as src, open(dict_db_path, "wb") as dst:
            dst.write(src.read())

    if os.path.exists(OUT_DB):
        os.remove(OUT_DB)

    src_conn = sqlite3.connect(main_db_path)
    dict_conn = sqlite3.connect(dict_db_path)
    dst_conn = sqlite3.connect(OUT_DB)

    src_cur = src_conn.cursor()
    dict_cur = dict_conn.cursor()
    dst_cur = dst_conn.cursor()

    dst_cur.executescript("""
        PRAGMA journal_mode = OFF;
        PRAGMA synchronous = OFF;

        CREATE TABLE books (
            id INTEGER PRIMARY KEY,
            testament INTEGER NOT NULL,
            book_order INTEGER NOT NULL,
            name_kr TEXT NOT NULL,
            name_kr_short TEXT NOT NULL,
            name_en TEXT NOT NULL,
            name_jp TEXT NOT NULL,
            name_cn TEXT NOT NULL,
            chapter_count INTEGER NOT NULL,
            chosung TEXT NOT NULL
        );

        CREATE TABLE verses (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            version TEXT NOT NULL,
            book_id INTEGER NOT NULL,
            chapter INTEGER NOT NULL,
            verse INTEGER NOT NULL,
            text TEXT NOT NULL
        );

        CREATE TABLE hymns (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            type TEXT NOT NULL,
            number INTEGER NOT NULL,
            title TEXT NOT NULL,
            title_chosung TEXT NOT NULL,
            lyrics TEXT NOT NULL,
            has_score INTEGER NOT NULL
        );

        CREATE TABLE hymn_themes (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            type TEXT NOT NULL,
            theme TEXT NOT NULL,
            area TEXT NOT NULL,
            start_num INTEGER NOT NULL,
            end_num INTEGER NOT NULL,
            count INTEGER NOT NULL
        );

        CREATE TABLE versicles (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            type TEXT NOT NULL,
            number INTEGER NOT NULL,
            title TEXT NOT NULL,
            content TEXT NOT NULL
        );

        CREATE TABLE worship_docs (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            doc_key TEXT NOT NULL UNIQUE,
            title TEXT NOT NULL,
            content TEXT NOT NULL
        );

        CREATE TABLE dictionary (
            id INTEGER PRIMARY KEY,
            word TEXT NOT NULL,
            word_chosung TEXT NOT NULL,
            content TEXT NOT NULL
        );
    """)

    # 1. Books (66 books)
    old_cats = src_cur.execute("SELECT _id, num, name_kr0, name_en, name_jp, name_cn FROM old_category ORDER BY _id").fetchall()
    new_cats = src_cur.execute("SELECT _id, num, name_kr0, name_en, name_jp, name_cn FROM new_category ORDER BY _id").fetchall()
    assert len(old_cats) == 39, f"Expected 39 old books, got {len(old_cats)}"
    assert len(new_cats) == 27, f"Expected 27 new books, got {len(new_cats)}"

    old_chapter_map = []  # list of (book_id, chapter) for _id 1..929
    new_chapter_map = []  # list of (book_id, chapter) for _id 1..260

    book_rows = []
    for idx, (_, num, kr, en, jp, cn) in enumerate(old_cats):
        book_id = idx + 1
        short_kr = SHORT_NAMES_KR[book_id - 1]
        book_rows.append((book_id, 0, idx + 1, kr.strip(), short_kr, en.strip(), jp.strip(), cn.strip(), num, to_chosung(kr.strip())))
        for ch in range(1, num + 1):
            old_chapter_map.append((book_id, ch))

    for idx, (_, num, kr, en, jp, cn) in enumerate(new_cats):
        book_id = 39 + idx + 1
        short_kr = SHORT_NAMES_KR[book_id - 1]
        book_rows.append((book_id, 1, idx + 1, kr.strip(), short_kr, en.strip(), jp.strip(), cn.strip(), num, to_chosung(kr.strip())))
        for ch in range(1, num + 1):
            new_chapter_map.append((book_id, ch))

    assert len(old_chapter_map) == 929
    assert len(new_chapter_map) == 260

    dst_cur.executemany(
        "INSERT INTO books VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
        book_rows
    )
    print(f"Inserted {len(book_rows)} books.")

    # 2. Bible verses (5 versions)
    versions = [
        ("kr0", "old_kr_t0", "new_kr_t0"),
        ("kr1", "old_kr_t1", "new_kr_t1"),
        ("en0", "old_en_t0", "new_en_t0"),
        ("jp0", "old_jp_t0", "new_jp_t0"),
        ("cn0", "old_cn_t0", "new_cn_t0"),
    ]
    total_verses = 0
    for ver_code, old_tbl, new_tbl in versions:
        batch = []
        for tbl, ch_map in [(old_tbl, old_chapter_map), (new_tbl, new_chapter_map)]:
            rows = src_cur.execute(f"SELECT _id, content FROM {tbl} ORDER BY _id").fetchall()
            assert len(rows) == len(ch_map), f"{tbl}: expected {len(ch_map)} rows, got {len(rows)}"
            for row_idx, (_, content) in enumerate(rows):
                book_id, chapter = ch_map[row_idx]
                if not content:
                    continue
                parts = content.split("|")
                # Trim trailing empty segment if string ended with '|'
                while parts and parts[-1].strip() == "":
                    parts.pop()
                for v_idx, v_text in enumerate(parts, start=1):
                    batch.append((ver_code, book_id, chapter, v_idx, v_text.strip()))
        dst_cur.executemany(
            "INSERT INTO verses (version, book_id, chapter, verse, text) VALUES (?, ?, ?, ?, ?)",
            batch
        )
        total_verses += len(batch)
        print(f"Inserted version '{ver_code}': {len(batch)} verses.")

    # 3. Hymns (new 645 + sum 558)
    for htype, tbl, has_score in [("new", "hymn_new", 1), ("sum", "hymn_sum", 0)]:
        rows = src_cur.execute(f"SELECT _id, name, text FROM {tbl} ORDER BY _id").fetchall()
        batch = []
        for num, name, raw_text in rows:
            title = (name or "").strip()
            lyrics = (raw_text or "").replace("|", "\n").strip()
            # Clean redundant leading/trailing spaces per line
            lyrics = "\n".join(line.strip() for line in lyrics.splitlines())
            batch.append((htype, num, title, to_chosung(title), lyrics, has_score))
        dst_cur.executemany(
            "INSERT INTO hymns (type, number, title, title_chosung, lyrics, has_score) VALUES (?, ?, ?, ?, ?, ?)",
            batch
        )
        print(f"Inserted hymns '{htype}': {len(batch)} songs.")

    # 4. Hymn themes
    for htype, tbl in [("new", "hymn_new_theme_list"), ("sum", "hymn_sum_theme_list")]:
        rows = src_cur.execute(f"SELECT _id, theme, area, gap FROM {tbl} ORDER BY _id").fetchall()
        batch = []
        for _, theme, area, gap in rows:
            area_str = (area or "").strip()
            nums = [int(x) for x in re.findall(r"\d+", area_str)]
            start_num = nums[0] if nums else 1
            end_num = nums[-1] if nums else start_num
            cnt = int(gap) if (gap and str(gap).isdigit()) else (end_num - start_num + 1)
            batch.append((htype, (theme or "").strip(), area_str, start_num, end_num, cnt))
        dst_cur.executemany(
            "INSERT INTO hymn_themes (type, theme, area, start_num, end_num, count) VALUES (?, ?, ?, ?, ?, ?)",
            batch
        )
        print(f"Inserted hymn_themes '{htype}': {len(batch)} themes.")

    # 5. Versicles (교독문)
    for vtype, tbl in [("new", "versicle_kr0"), ("old", "versicle_kr1")]:
        rows = src_cur.execute(f"SELECT _id, subject, content FROM {tbl} ORDER BY _id").fetchall()
        batch = []
        for num, subject, content in rows:
            batch.append((vtype, num, (subject or "").strip(), (content or "").strip()))
        dst_cur.executemany(
            "INSERT INTO versicles (type, number, title, content) VALUES (?, ?, ?, ?)",
            batch
        )
        print(f"Inserted versicles '{vtype}': {len(batch)} items.")

    # 6. Worship Docs (주기도문, 사도신경, 십계명, 신앙고백)
    for_text_row = src_cur.execute("SELECT LordsPrayer, TheCreed, TenCommendment, Confession FROM for_text LIMIT 1").fetchone()
    if for_text_row:
        docs = [
            ("lords_prayer", "주기도문", for_text_row[0]),
            ("apostles_creed", "사도신경", for_text_row[1]),
            ("ten_commandments", "십계명", for_text_row[2]),
            ("confession", "신앙고백", for_text_row[3]),
        ]
        for key, title, raw in docs:
            cleaned = raw or ""
            if "|" in cleaned:
                cleaned = cleaned.split("|", 1)[1]
            cleaned = clean_html_text(cleaned)
            dst_cur.execute("INSERT INTO worship_docs (doc_key, title, content) VALUES (?, ?, ?)", (key, title, cleaned))
        print("Inserted 4 worship_docs.")

    # 7. Bible Dictionary (9,021 entries)
    dict_rows = dict_cur.execute("SELECT _id, words, contents FROM bible_dictionary ORDER BY _id").fetchall()
    dict_batch = []
    for did, word, content in dict_rows:
        w = (word or "").strip()
        c = (content or "").replace("//", "\n").strip()
        dict_batch.append((did, w, to_chosung(w), c))
    dst_cur.executemany("INSERT INTO dictionary VALUES (?, ?, ?, ?)", dict_batch)
    print(f"Inserted dictionary: {len(dict_batch)} entries.")

    # Create indexes for fast lookup and search
    print("Creating indexes...")
    dst_cur.executescript("""
        CREATE INDEX idx_verses_lookup ON verses(version, book_id, chapter, verse);
        CREATE INDEX idx_verses_ver_book ON verses(version, book_id);
        CREATE UNIQUE INDEX idx_hymns_type_num ON hymns(type, number);
        CREATE INDEX idx_hymns_type_chosung ON hymns(type, title_chosung);
        CREATE INDEX idx_dict_word ON dictionary(word);
        CREATE INDEX idx_dict_chosung ON dictionary(word_chosung);
        VACUUM;
    """)

    dst_conn.commit()
    dst_conn.close()
    src_conn.close()
    dict_conn.close()

    # Clean temp
    for fn in [main_db_path, dict_db_path]:
        if os.path.exists(fn):
            os.remove(fn)
    if os.path.exists(TEMP_DIR):
        os.rmdir(TEMP_DIR)

    db_size_mb = os.path.getsize(OUT_DB) / (1024 * 1024)
    print(f"DONE! Generated {OUT_DB} ({db_size_mb:.2f} MB), total verses={total_verses}")

if __name__ == "__main__":
    main()
