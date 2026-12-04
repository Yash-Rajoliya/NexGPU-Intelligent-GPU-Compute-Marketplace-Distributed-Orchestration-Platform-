
"""FastAPI entry point for prediction and model-management APIs."""

from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from api.health_api import router as health_router
from api.prediction_api import router as prediction_router
from config import get_settings
from utils.logging import configure_logging, get_logger


settings = get_settings()
configure_logging(settings.log_level)
logger = get_logger(__name__)


@asynccontextmanager
async def lifespan(app: FastAPI):
    logger.info(
        "prediction_service_starting",
        extra={"environment": settings.environment},
    )
    yield
    logger.info("prediction_service_stopping")


app = FastAPI(
    title="DGCM Prediction Service",
    description=(
        "Forecasts workload duration, GPU memory, capacity demand "
        "and marketplace prices."
    ),
    version="1.0.0",
    lifespan=lifespan,
)

if settings.cors_origins:
    app.add_middleware(
        CORSMiddleware,
        allow_origins=settings.cors_origins,
        allow_credentials=False,
        allow_methods=["GET", "POST"],
        allow_headers=["Authorization", "Content-Type", "X-Correlation-ID"],
    )

app.include_router(health_router, prefix="/health", tags=["health"])
app.include_router(prediction_router, prefix="/v1/predictions", tags=["predictions"])


@app.get("/", include_in_schema=False)
def root() -> dict[str, str]:
    return {
        "service": "prediction-service",
        "status": "running",
        "docs": "/docs",
    }
