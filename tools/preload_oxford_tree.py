import re
import shutil
import sqlite3
import time
import uuid
from pathlib import Path


WORKSPACE = Path(r"C:\Users\yumx\CodeBuddy\Claw")
PDF_ROOT = Path(r"D:\夸克下载\牛津树资源\01-牛津1-9阶绘本")
AUDIO_ROOT = Path(r"D:\夸克下载\牛津树资源\03-【英音】牛津树1-9级")
TEMP_ROOT = WORKSPACE / "temp_oxford_seed"
DB_PATH = WORKSPACE / "temp_local_reading_db.sqlite"
APP_FILES_ROOT = "/data/user/0/com.localreading.app/files"


SUFFIX_PATTERNS = [
    r"【.*?】",
    r"\(无字书\)",
    r"（无字书）",
    r"--英音",
]


def extract_level(name: str) -> int | None:
    match = re.search(r"\((\d+)\)", name)
    return int(match.group(1)) if match else None


def extract_prefix(filename: str) -> str | None:
    match = re.match(r"^(\d+-\d+)", filename)
    return match.group(1) if match else None


def clean_title(filename: str, prefix: str) -> str:
    name = Path(filename).stem
    if name.startswith(prefix):
        name = name[len(prefix):]
    name = name.strip(" -_")
    for pattern in SUFFIX_PATTERNS:
        name = re.sub(pattern, "", name, flags=re.IGNORECASE)
    name = name.replace("_", " ").replace("&#39;", "'").replace(" ,", ",")
    name = re.sub(r"\s+", " ", name).strip(" -_")
    return name or prefix


def audio_folder_for_level(level: int) -> Path | None:
    target = f"【英音】级别 ({level})"
    folder = AUDIO_ROOT / target
    return folder if folder.exists() else None


def mime_for_suffix(path: Path) -> str | None:
    suffix = path.suffix.lower()
    return {
        ".pdf": "application/pdf",
        ".mp3": "audio/mpeg",
        ".mp4": "video/mp4",
        ".jpg": "image/jpeg",
        ".jpeg": "image/jpeg",
        ".png": "image/png",
        ".webp": "image/webp",
    }.get(suffix)


def build_seed() -> None:
    if TEMP_ROOT.exists():
        shutil.rmtree(TEMP_ROOT)
    TEMP_ROOT.mkdir(parents=True, exist_ok=True)

    conn = sqlite3.connect(DB_PATH)
    cur = conn.cursor()

    for table in ("assets", "lesson_images", "learning_progress", "lessons", "courses", "check_ins"):
        cur.execute(f"DELETE FROM {table}")

    now = int(time.time() * 1000)
    courses_dir = TEMP_ROOT / "courses"
    imported_counts = []

    for pdf_level_dir in sorted(PDF_ROOT.iterdir()):
        if not pdf_level_dir.is_dir():
            continue

        level = extract_level(pdf_level_dir.name)
        if level is None:
            continue

        audio_dir = audio_folder_for_level(level)
        audio_map = {}
        if audio_dir and audio_dir.exists():
            for audio_file in sorted(audio_dir.glob("*.mp3")):
                prefix = extract_prefix(audio_file.name)
                if prefix and prefix not in audio_map:
                    audio_map[prefix] = audio_file

        course_id = str(uuid.uuid4())
        course_title = f"牛津树 Level {level}"
        course_dir = courses_dir / course_id
        course_dir.mkdir(parents=True, exist_ok=True)

        cur.execute(
            "INSERT INTO courses (id, title, description, coverPath, level, createdAt, updatedAt) VALUES (?, ?, ?, ?, ?, ?, ?)",
            (
                course_id,
                course_title,
                f"从本地资源预置导入，包含级别 {level} 的绘本和配套音频。",
                None,
                level,
                now,
                now,
            ),
        )

        lesson_count = 0
        seen_audio_prefixes = set()

        for pdf_file in sorted(pdf_level_dir.glob("*.pdf")):
            prefix = extract_prefix(pdf_file.name)
            if not prefix:
                continue

            lesson_id = str(uuid.uuid4())
            lesson_dir = course_dir / lesson_id
            lesson_dir.mkdir(parents=True, exist_ok=True)
            title = clean_title(pdf_file.name, prefix)

            cur.execute(
                "INSERT INTO lessons (id, courseId, title, sortOrder, audioPath, videoPath, duration, createdAt) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                (lesson_id, course_id, title, lesson_count, None, None, 0, now),
            )

            assets_to_copy: list[tuple[Path, str, str, str, int, str, int | None]] = []

            pdf_dest_name = pdf_file.name
            pdf_internal_path = f"{APP_FILES_ROOT}/courses/{course_id}/{lesson_id}/{pdf_dest_name}"
            assets_to_copy.append((pdf_file, "pdf", pdf_dest_name, pdf_internal_path, 0, "main", None))

            audio_file = audio_map.get(prefix)
            if audio_file and prefix not in seen_audio_prefixes:
                seen_audio_prefixes.add(prefix)
                audio_dest_name = audio_file.name
                audio_internal_path = f"{APP_FILES_ROOT}/courses/{course_id}/{lesson_id}/{audio_dest_name}"
                assets_to_copy.append((audio_file, "audio", audio_dest_name, audio_internal_path, 1, "main", None))

            for source_path, asset_type, dest_name, internal_path, sort_order, role, page_index in assets_to_copy:
                shutil.copy2(source_path, lesson_dir / dest_name)
                cur.execute(
                    """
                    INSERT INTO assets
                    (id, lessonId, assetType, fileName, mimeType, localPath, sortOrder, role, pageIndex, metadataJson, createdAt)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    (
                        str(uuid.uuid4()),
                        lesson_id,
                        asset_type,
                        dest_name,
                        mime_for_suffix(source_path),
                        internal_path,
                        sort_order,
                        role,
                        page_index,
                        None,
                        now,
                    ),
                )

            lesson_count += 1

        imported_counts.append((course_title, lesson_count))

    conn.commit()
    conn.close()

    for title, count in imported_counts:
        print(f"{title}: {count} lessons")


if __name__ == "__main__":
    build_seed()
