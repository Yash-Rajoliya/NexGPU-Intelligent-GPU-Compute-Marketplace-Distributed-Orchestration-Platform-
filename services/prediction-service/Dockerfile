FROM python:3.11-slim AS runtime
WORKDIR /app

ENV PYTHONPATH=/app/src/main/python \
    PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY src ./src
COPY models ./models

EXPOSE 8088

CMD ["uvicorn", "dgcm_prediction.main:app", "--host", "0.0.0.0", "--port", "8088"]