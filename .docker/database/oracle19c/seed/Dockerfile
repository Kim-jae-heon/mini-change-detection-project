FROM python:3.12-slim

# GDAL·shapely 없이 최소 의존성만 사용 (fiona: GDAL 빌드 실패, shapely: Apple Silicon에서 SIGILL)
RUN pip install --no-cache-dir "pyshp>=2.3,<4" "oracledb>=2,<4"

COPY seed-lrm.py /seed/

ENTRYPOINT ["python", "-u", "/seed/seed-lrm.py"]
