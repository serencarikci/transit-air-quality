#!/usr/bin/env bash

set -euo pipefail

BOOTSTRAP="${KAFKA_BOOTSTRAP_SERVERS:-kafka:9092}"
PARTITIONS="${KAFKA_TOPIC_PARTITIONS:-6}"
RF="${KAFKA_TOPIC_REPLICATION_FACTOR:-1}"

if [ -x /opt/bitnami/kafka/bin/kafka-topics.sh ]; then
  TOPICS_SH=/opt/bitnami/kafka/bin/kafka-topics.sh
elif [ -x /opt/kafka/bin/kafka-topics.sh ]; then
  TOPICS_SH=/opt/kafka/bin/kafka-topics.sh
else
  TOPICS_SH=$(command -v kafka-topics.sh)
fi

topics=(
  "transit.telemetry.raw.v1"
  "transit.telemetry.validated.v1"
  "transit.telemetry.invalid.v1"
  "transit.telemetry.late.v1"
  "transit.passenger.raw.v1"
  "transit.passenger.validated.v1"
  "transit.air-quality.aggregate.v1"
  "transit.occupancy.aggregate.v1"
  "transit.data-quality.issue.v1"
  "transit.alert.created.v1"
  "transit.prediction.requested.v1"
  "transit.prediction.completed.v1"
  "transit.import.status.v1"
)

echo "Creating topics on ${BOOTSTRAP} (partitions=${PARTITIONS}, rf=${RF})"

for topic in "${topics[@]}"; do
  "${TOPICS_SH}" \
    --bootstrap-server "${BOOTSTRAP}" \
    --create \
    --if-not-exists \
    --topic "${topic}" \
    --partitions "${PARTITIONS}" \
    --replication-factor "${RF}"
done

echo "Topic list:"
"${TOPICS_SH}" --bootstrap-server "${BOOTSTRAP}" --list
