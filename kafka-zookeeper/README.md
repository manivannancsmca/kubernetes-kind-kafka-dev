# Apache Kafka on KIND Kubernetes - Deployment Guide
## 3 Brokers + Zookeeper

---

## File Structure


kafka-k8s/
├── 00-namespace.yaml     # Kafka namespace
├── 01-zookeeper.yaml     # Zookeeper StatefulSet + Service
├── 02-kafka.yaml         # Kafka 3-broker StatefulSet + Services
├── 03-kafka-client.yaml  # Client pod for testing
└── README.md


---

## Step 1: Deploy Everything


# Apply all manifests in order
kubectl apply -f 00-namespace.yaml
kubectl apply -f 01-zookeeper.yaml
kubectl apply -f 02-kafka.yaml
kubectl apply -f 03-kafka-client.yaml


Or apply all at once:

kubectl apply -f .


---

## Step 2: Wait for Pods to be Ready


# Watch pods come up (wait until all show 1/1 Running)
kubectl get pods -n kafka -w

# Expected output:
# NAME           READY   STATUS    NODE
# zookeeper-0    1/1     Running   kind-worker
# kafka-0        1/1     Running   kind-worker
# kafka-1        1/1     Running   kind-worker2
# kafka-2        1/1     Running   kind-worker3
# kafka-client   1/1     Running   kind-worker

# Check which node each broker is on (anti-affinity verification)
kubectl get pods -n kafka -o wide


---

## Step 3: Create a Topic


# Exec into the client pod
kubectl exec -it kafka-client -n kafka -- bash

# Create a topic with 3 partitions, replication factor 3
kafka-topics \
  --bootstrap-server kafka-bootstrap.kafka.svc.cluster.local:9092 --create --topic my-topic --partitions 3 --replication-factor 3

# List all topics
kafka-topics --bootstrap-server kafka-bootstrap.kafka.svc.cluster.local:9092 --list

# Describe topic (shows partition/leader/replica layout)
kafka-topics --bootstrap-server kafka-bootstrap.kafka.svc.cluster.local:9092 --describe --topic my-topic


---

## Step 4: Produce Messages


# Open Terminal 1 - Start Producer
kubectl exec -it kafka-client -n kafka -- \
  kafka-console-producer --bootstrap-server kafka-bootstrap.kafka.svc.cluster.local:9092 --topic my-topic

# Type messages and press Enter to send:
> Hello from Kafka!
> Message 2
> Testing 3-broker cluster


---

## Step 5: Consume Messages


# Open Terminal 2 - Start Consumer (reads from beginning)
kubectl exec -it kafka-client -n kafka -- \
  kafka-console-consumer --bootstrap-server kafka-bootstrap.kafka.svc.cluster.local:9092 --topic my-topic --from-beginning --group my-consumer-group


---

## Useful Commands

### Topic Management

# Delete a topic
kafka-topics --bootstrap-server kafka-bootstrap.kafka.svc.cluster.local:9092 --delete --topic my-topic

# Increase partitions (can only increase, not decrease)
kafka-topics --bootstrap-server kafka-bootstrap.kafka.svc.cluster.local:9092 --alter --topic my-topic --partitions 6


### Consumer Group Inspection

# List all consumer groups
kafka-consumer-groups --bootstrap-server kafka-bootstrap.kafka.svc.cluster.local:9092 --list

# Describe a consumer group (shows lag)
kafka-consumer-groups --bootstrap-server kafka-bootstrap.kafka.svc.cluster.local:9092 --describe --group my-consumer-group

# Reset consumer group offset to beginning
kafka-consumer-groups \
  --bootstrap-server kafka-bootstrap.kafka.svc.cluster.local:9092 \
  --group my-consumer-group \
  --topic my-topic \
  --reset-offsets \
  --to-earliest \
  --execute


### Broker / Cluster Health

# Check broker IDs registered in Zookeeper
kubectl exec -it zookeeper-0 -n kafka -- \
  zookeeper-shell localhost:2181 ls /brokers/ids

# Verify all 3 brokers are registered
kubectl exec -it zookeeper-0 -n kafka -- \
  zookeeper-shell localhost:2181 get /brokers/ids/0

# Check Kafka logs for a specific broker
kubectl logs kafka-0 -n kafka --tail=50
kubectl logs kafka-1 -n kafka --tail=50
kubectl logs kafka-2 -n kafka --tail=50


### Performance Testing

# Producer performance test (10000 messages, 1KB each)
kafka-producer-perf-test \
  --topic my-topic \
  --num-records 10000 \
  --record-size 1024 \
  --throughput -1 \
  --producer-props bootstrap.servers=kafka.kafka.svc.cluster.local:9092

# Consumer performance test
kafka-consumer-perf-test \
  --bootstrap-server kafka-bootstrap.kafka.svc.cluster.local:9092 \
  --topic my-topic \
  --messages 10000 \
  --group perf-test-group


---

## Bootstrap Addresses (inside cluster)

| Service | Address |
|---------|---------|
| Kafka (client) | `kafka.kafka.svc.cluster.local:9092` |
| Kafka broker 0 | `kafka-0.kafka-headless.kafka.svc.cluster.local:9092` |
| Kafka broker 1 | `kafka-1.kafka-headless.kafka.svc.cluster.local:9092` |
| Kafka broker 2 | `kafka-2.kafka-headless.kafka.svc.cluster.local:9092` |
| Zookeeper | `zookeeper.kafka.svc.cluster.local:2181` |

---

## Teardown


# Delete all Kafka resources
kubectl delete -f .

# Or delete the entire namespace
kubectl delete namespace kafka

