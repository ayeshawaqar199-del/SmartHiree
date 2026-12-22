FROM eclipse-temurin:21-jdk

ENV PYTHONUNBUFFERED=1 \
    PYTHONDONTWRITEBYTECODE=1 \
    DJANGO_DEBUG=false \
    SMARTHIRE_DB=sqlite \
    SMARTHIRE_SQLITE_PATH=/data/db.sqlite3 \
    DJANGO_MEDIA_ROOT=/data/media \
    PATH="/opt/smarthire-venv/bin:$PATH"

RUN apt-get update \
    && apt-get install -y --no-install-recommends python3 python3-pip python3-venv \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY requirements.txt ./
RUN python3 -m venv /opt/smarthire-venv \
    && /opt/smarthire-venv/bin/pip install --no-cache-dir -r requirements.txt

COPY . .
RUN mkdir -p socketprogramminglab/out \
    && javac -encoding UTF-8 -d socketprogramminglab/out socketprogramminglab/Server.java socketprogramminglab/Client.java \
    && chmod +x railway-start.sh

CMD ["./railway-start.sh"]
