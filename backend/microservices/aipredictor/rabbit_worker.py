import json
import logging
import os
import threading

import pika

EXCHANGE = "ecoschool.events"
REQUEST_QUEUE = "ai.predict.requests"
REQUEST_ROUTING_KEY = "ai.predict.request"
RABBITMQ_HOST = os.getenv("RABBITMQ_HOST", "localhost")
RABBITMQ_PORT = int(os.getenv("RABBITMQ_PORT", "5672"))

logger = logging.getLogger("ai-predictor.rabbitmq")


def run_rabbitmq_consumer(stop_event: threading.Event, handle_request):
    while not stop_event.is_set():
        connection = None
        try:
            connection = pika.BlockingConnection(
                pika.ConnectionParameters(
                    host=RABBITMQ_HOST,
                    port=RABBITMQ_PORT,
                    credentials=pika.PlainCredentials("guest", "guest"),
                    heartbeat=60,
                    blocked_connection_timeout=300,
                )
            )
            channel = connection.channel()
            channel.exchange_declare(exchange=EXCHANGE, exchange_type="topic", durable=True)
            channel.queue_declare(queue=REQUEST_QUEUE, durable=True)
            channel.queue_bind(
                queue=REQUEST_QUEUE,
                exchange=EXCHANGE,
                routing_key=REQUEST_ROUTING_KEY,
            )
            channel.basic_qos(prefetch_count=1)

            def on_request(ch, method, props, body):
                try:
                    payload = json.loads(body.decode("utf-8"))
                    result = handle_request(payload)
                except Exception as exc:
                    logger.exception("Failed to handle RabbitMQ prediction request")
                    result = {"error": str(exc)}

                if props.reply_to:
                    ch.basic_publish(
                        exchange="",
                        routing_key=props.reply_to,
                        body=json.dumps(result).encode("utf-8"),
                        properties=pika.BasicProperties(
                            correlation_id=props.correlation_id,
                            content_type="application/json",
                        ),
                    )
                ch.basic_ack(delivery_tag=method.delivery_tag)

            channel.basic_consume(queue=REQUEST_QUEUE, on_message_callback=on_request)
            logger.info("RabbitMQ consumer listening on queue '%s'", REQUEST_QUEUE)

            while not stop_event.is_set():
                connection.process_data_events(time_limit=1)
        except Exception as exc:
            if not stop_event.is_set():
                logger.warning("RabbitMQ connection error (%s); retrying in 5s", exc)
                stop_event.wait(5)
        finally:
            if connection is not None and connection.is_open:
                try:
                    connection.close()
                except Exception:
                    pass
