# 🚀 kind (Kubernetes in Docker) — Windows 10 Setup Guide

> A complete guide to install **kind** on Windows 10 and create a multi-node Kubernetes cluster (1 Master + 3 Workers).

---

## 📋 Table of Contents

- [What is kind?](#what-is-kind)
- [Architecture Overview](#architecture-overview)
- [Prerequisites](#prerequisites)
- [Step 1 — Install Docker Desktop](#step-1--install-docker-desktop)
- [Step 2 — Install kubectl](#step-2--install-kubectl)
- [Step 3 — Install kind](#step-3--install-kind)
- [Step 4 — Create the Cluster Config](#step-4--create-the-cluster-config)
- [Step 5 — Create the Cluster](#step-5--create-the-cluster)
- [Step 6 — Verify the Cluster](#step-6--verify-the-cluster)
- [Useful Commands](#useful-commands)
- [Troubleshooting](#troubleshooting)

---

## What is kind?

**kind** (Kubernetes IN Docker) is a tool for running local Kubernetes clusters using Docker containers as "nodes". It is ideal for:

- Local development and testing
- CI/CD pipelines
- Learning Kubernetes without a cloud provider

**Official site:** https://kind.sigs.k8s.io

---

## Architecture Overview

```
┌─────────────────────────────────────────────────┐
│               Windows 10 Host                   │
│                                                 │
│   ┌─────────────────────────────────────────┐   │
│   │           Docker Desktop                │   │
│   │                                         │   │
│   │  ┌──────────────────────────────────┐   │   │
│   │  │        kind Cluster              │   │   │
│   │  │                                  │   │   │
│   │  │  ┌────────────────────────────┐  │   │   │
│   │  │  │  control-plane (Master)    │  │   │   │
│   │  │  │  my-cluster-control-plane  │  │   │   │
│   │  │  └────────────────────────────┘  │   │   │
│   │  │  ┌──────────┐  ┌──────────┐      │   │   │
│   │  │  │ worker 1 │  │ worker 2 │      │   │   │
│   │  │  └──────────┘  └──────────┘      │   │   │
│   │  │  ┌──────────┐                    │   │   │
│   │  │  │ worker 3 │                    │   │   │
│   │  │  └──────────┘                    │   │   │
│   │  └──────────────────────────────────┘   │   │
│   └─────────────────────────────────────────┘   │
└─────────────────────────────────────────────────┘
```

Each node runs as a **Docker container** on your Windows 10 machine.

---

## Prerequisites

| Requirement | Minimum Version | Notes |
|---|---|---|
| Windows 10 | 1903 (Build 18362) or later | 64-bit required |
| WSL 2 | Latest | Required by Docker Desktop |
| RAM | 8 GB | 16 GB recommended |
| Disk Space | 10 GB free | For Docker images |
| Docker Desktop | 4.x or later | Must be running before using kind |

---

## Step 1 — Install Docker Desktop

### 1.1 Enable WSL 2 (Required)

Open **PowerShell as Administrator** and run:

```powershell
wsl --install
```

Restart your PC after this completes.

### 1.2 Download and Install Docker Desktop

1. Go to: https://www.docker.com/products/docker-desktop
2. Click **Download for Windows**
3. Run the installer (`Docker Desktop Installer.exe`)
4. During install, ensure **"Use WSL 2 instead of Hyper-V"** is checked
5. Click **OK** and follow the wizard
6. **Restart your PC** after installation

### 1.3 Start and Verify Docker

1. Launch **Docker Desktop** from the Start menu
2. Wait until the whale icon 🐳 in the system tray is **stable** (not animating)
3. Open PowerShell and verify:

```powershell
docker version
```

Expected output (example):
```
Client:
 Version:           25.0.3
 ...
Server: Docker Desktop
 Engine:
  Version:          25.0.3
  ...
```

---

## Step 2 — Install kubectl

kubectl is the command-line tool to interact with your Kubernetes cluster.

### 2.1 Download kubectl

Open **PowerShell** and run:

```powershell
curl.exe -LO "https://dl.k8s.io/release/v1.29.0/bin/windows/amd64/kubectl.exe"
```

### 2.2 Move to a Permanent Location

```powershell
# Create directory
New-Item -ItemType Directory -Force -Path "C:\kubectl"

# Move the binary
Move-Item .\kubectl.exe C:\kubectl\kubectl.exe
```

### 2.3 Add kubectl to System PATH

1. Press `Win + S` → search **"Edit the system environment variables"**
2. Click **Environment Variables**
3. Under **System Variables**, find `Path` → click **Edit**
4. Click **New** → type `C:\kubectl`
5. Click **OK** on all dialogs

### 2.4 Verify kubectl

Open a **new** PowerShell window and run:

```powershell
kubectl version --client
```

Expected output:
```
Client Version: v1.29.0
Kustomize Version: v5.0.4-0.20230601165947-6ce0bf390ce3
```

---

## Step 3 — Install kind

### 3.1 Download kind Binary

Open **PowerShell as Administrator** and run:

```powershell
curl.exe -Lo kind.exe https://kind.sigs.k8s.io/dl/v0.22.0/kind-windows-amd64
```

### 3.2 Move to a Permanent Location

```powershell
# Create directory
New-Item -ItemType Directory -Force -Path "C:\kind"

# Move the binary
Move-Item .\kind.exe C:\kind\kind.exe
```

### 3.3 Add kind to System PATH

Follow the same PATH steps as kubectl above, but add `C:\kind` instead.

### 3.4 Verify kind Installation

Open a **new** PowerShell window and run:

```powershell
kind version
```

Expected output:
```
kind v0.22.0 go1.21.7 windows/amd64
```

---

## Step 4 — Create the Cluster Config

Create a YAML config file that defines 1 master node and 3 worker nodes.

### 4.1 Create the Config File

Create the file at `C:\Users\YourName\kind-cluster.yaml`:

```yaml
kind: Cluster
apiVersion: kind.x-k8s.io/v1alpha4
nodes:
  - role: control-plane     # Master node
  - role: worker            # Worker node 1
  - role: worker            # Worker node 2
  - role: worker            # Worker node 3
```

> 💡 You can save this file anywhere. Just remember the path for the next step.

### 4.2 (Optional) Config with Port Mapping

If you want to expose a port from the cluster to your localhost, use this extended config:

```yaml
kind: Cluster
apiVersion: kind.x-k8s.io/v1alpha4
nodes:
  - role: control-plane
    extraPortMappings:
      - containerPort: 30000
        hostPort: 30000
        protocol: TCP
  - role: worker
  - role: worker
  - role: worker
```

---

## Step 5 — Create the Cluster

### 5.1 Run the Create Command

```powershell
kind create cluster --name my-cluster --config C:\Users\YourName\kind-cluster.yaml
```

> ⏳ This will take **2–5 minutes** on first run as Docker pulls the node images.

### 5.2 Expected Output

```
Creating cluster "my-cluster" ...
 ✓ Ensuring node image (kindest/node:v1.29.2) 🖼
 ✓ Preparing nodes 📦 📦 📦 📦
 ✓ Writing configuration 📜
 ✓ Starting control-plane 🕹️
 ✓ Installing CNI 🔌
 ✓ Installing StorageClass 💾
 ✓ Joining worker nodes 🚜
Set kubectl context to "kind-my-cluster"
You can now use your cluster with:

kubectl cluster-info --context kind-my-cluster

Thanks for using kind! 😊
```

---

## Step 6 — Verify the Cluster

### 6.1 Check All Nodes

```powershell
kubectl get nodes
```

Expected output:
```
NAME                       STATUS   ROLES           AGE   VERSION
my-cluster-control-plane   Ready    control-plane   2m    v1.29.2
my-cluster-worker          Ready    <none>          2m    v1.29.2
my-cluster-worker2         Ready    <none>          2m    v1.29.2
my-cluster-worker3         Ready    <none>          2m    v1.29.2
```

### 6.2 Check Cluster Info

```powershell
kubectl cluster-info --context kind-my-cluster
```

### 6.3 Check All System Pods

```powershell
kubectl get pods -n kube-system
```

All pods should show `Running` status.

### 6.4 Check Docker Containers

```powershell
docker ps
```

You should see 4 containers (1 control-plane + 3 workers).

---

## Useful Commands

### kind Commands

| Command | Description |
|---|---|
| `kind get clusters` | List all kind clusters |
| `kind create cluster --name <name>` | Create a new cluster |
| `kind delete cluster --name <name>` | Delete a cluster |
| `kind get nodes --name <cluster>` | List nodes of a cluster |
| `kind load docker-image <image> --name <cluster>` | Load a local Docker image into the cluster |
| `kind export logs --name <cluster>` | Export cluster logs for debugging |

### kubectl Commands

| Command | Description |
|---|---|
| `kubectl get nodes` | List all nodes |
| `kubectl get pods -A` | List all pods across namespaces |
| `kubectl config get-contexts` | List all kubeconfig contexts |
| `kubectl config use-context kind-my-cluster` | Switch to your kind cluster context |
| `kubectl describe node <node-name>` | Detailed info about a node |
| `kubectl apply -f <file>.yaml` | Deploy a resource from YAML |
| `kubectl delete -f <file>.yaml` | Remove a deployed resource |

---

## Troubleshooting

### ❌ Docker is not running

**Error:** `ERROR: failed to create cluster: running kind with rootless provider requires setting...`

**Fix:** Make sure Docker Desktop is started and the whale icon is stable in the system tray before running any kind commands.

---

### ❌ WSL 2 not installed

**Error:** `WSL 2 installation is incomplete`

**Fix:**
```powershell
# Run as Administrator
wsl --install
wsl --set-default-version 2
```
Then restart your PC.

---

### ❌ kind or kubectl not found

**Error:** `'kind' is not recognized as an internal or external command`

**Fix:** Ensure the folder path (`C:\kind` or `C:\kubectl`) is correctly added to your **System PATH** and that you've opened a **new** PowerShell window after making the change.

---

### ❌ Nodes stuck in NotReady

**Fix:** Wait 1–2 minutes after cluster creation. If still not ready, check CNI pods:
```powershell
kubectl get pods -n kube-system
```
Look for any pods in `Pending` or `CrashLoopBackOff` and describe them:
```powershell
kubectl describe pod <pod-name> -n kube-system
```

---

### ❌ Port conflict on cluster creation

**Error:** `Ports are not available: listen tcp 0.0.0.0:XXXXX`

**Fix:** Change the `hostPort` in your `kind-cluster.yaml` to an unused port, or stop the application using that port.

---

## 📁 File Reference

| File | Path | Purpose |
|---|---|---|
| `kind.exe` | `C:\kind\kind.exe` | kind binary |
| `kubectl.exe` | `C:\kubectl\kubectl.exe` | kubectl binary |
| `kind-cluster.yaml` | `C:\Users\YourName\kind-cluster.yaml` | Cluster configuration |

---

## 🔗 References

- [kind Official Documentation](https://kind.sigs.k8s.io/docs/user/quick-start/)
- [kubectl Installation Guide](https://kubernetes.io/docs/tasks/tools/install-kubectl-windows/)
- [Docker Desktop for Windows](https://docs.docker.com/desktop/install/windows-install/)
- [WSL 2 Installation](https://learn.microsoft.com/en-us/windows/wsl/install)

---

> 📝 **Last Updated:** March 2026 | kind v0.22.0 | Kubernetes v1.29
