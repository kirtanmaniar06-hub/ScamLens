# Dataset v0.1 Scripts

All scripts in this directory use **explicit input/output paths**, fail safely when inputs are missing or outputs already exist, and **never overwrite source files**.

## Included Scripts (Python 3.10+ stdlib only)

1. **`summarize_dataset3.py`** — Computes safe aggregate counts from an existing private `dataset3` directory without printing or copying raw messages, links, or identifiers.
   ```bash
   python research/datasets/scripts/summarize_dataset3.py --input /path/to/private/dataset3 --output /path/to/summary.json
   ```
2. **`prepare_messages.py`** — Applies the documented Dataset 3 cleaning, masking, formula-neutralization, credential-hold, language-hint (heuristic mode; optional `langid` fallback), and normalized template-grouping pipeline to a CSV of messages. Writes `index.csv`, `working.csv`, and `holds.csv` to a new output directory.
   ```bash
   python research/datasets/scripts/prepare_messages.py --input /path/to/raw_messages.csv --output /path/to/new_out_dir
   ```
3. **`test_dataset_scripts.py`** — Offline `unittest` suite using **only harmless synthetic examples**. No real dataset rows are committed as test fixtures.
   ```bash
   python -m unittest discover -s research/datasets/scripts -v
   ```

## Historic `build_v3.py` and `validate.py`

- **`dataset3/08_validation_scripts/build_v3.py`** (kept privately in `dataset3`) requires the separate `dataset2` directory as input and Python `3.12` with `langid==1.1.6` and `numpy`. It **cannot** rebuild `dataset3` from the Dataset 3 snapshot alone.
- **`dataset3/08_validation_scripts/validate.py`** verifies internal hashes and invariants inside an existing `dataset3` snapshot (`python dataset3/08_validation_scripts/validate.py /path/to/dataset3`). Do not run a final empirical validation campaign as part of v0.1.
