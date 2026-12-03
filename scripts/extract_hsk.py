import json
import re
from pathlib import Path

import pdfplumber

SCRIPT_DIR = Path(__file__).resolve().parent
PDF_DIR = SCRIPT_DIR / "pdfs"
OUTPUT_PATH = SCRIPT_DIR.parent / "app" / "src" / "main" / "assets" / "hsk_vocab.json"

PDF_FILES = [
    (1, "hsk-1-vocabulary.pdf"),
    (2, "hsk-2-vocabulary.pdf"),
    (3, "hsk-3-vocabulary.pdf"),
    (4, "hsk-4-vocabulary.pdf"),
    (5, "hsk-5-vocabulary.pdf"),
]


def clean(text: str | None) -> str:
    if not text:
        return ""
    return re.sub(r"\s+", " ", text.replace("\n", "")).strip()


def main() -> None:
    seen_hanzi: set[str] = set()
    vocab_list: list[dict[str, object]] = []

    for level, filename in PDF_FILES:
        pdf_path = PDF_DIR / filename
        with pdfplumber.open(pdf_path) as pdf:
            for page in pdf.pages:
                tables = page.extract_tables()
                for table in tables:
                    for row in table:
                        if not row or len(row) < 6:
                            continue
                        idx, hanzi, pinyin, pos, english, example = [
                            clean(c) for c in row[:6]
                        ]
                        if not idx.isdigit() or not hanzi or hanzi in seen_hanzi:
                            continue
                        seen_hanzi.add(hanzi)
                        vocab_list.append(
                            {
                                "level": level,
                                "hanzi": hanzi,
                                "pinyin": pinyin,
                                "pos": pos,
                                "meaning": english,
                                "example": "" if example == "—" else example,
                            }
                        )

    OUTPUT_PATH.parent.mkdir(parents=True, exist_ok=True)
    with OUTPUT_PATH.open("w", encoding="utf-8") as f:
        json.dump(vocab_list, f, ensure_ascii=False, indent=2)

    print(f"Generated {OUTPUT_PATH} with {len(vocab_list)} unique words.")


if __name__ == "__main__":
    main()
