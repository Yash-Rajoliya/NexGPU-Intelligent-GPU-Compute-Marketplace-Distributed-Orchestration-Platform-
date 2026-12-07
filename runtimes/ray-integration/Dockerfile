FROM python:3.11-slim AS runtime
WORKDIR /app

ENV PYTHONPATH=/app/python \
    PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY python ./python
COPY configs ./configs

CMD ["pytest", "-q", "python/tests"]