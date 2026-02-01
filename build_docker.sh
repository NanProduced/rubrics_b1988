#!/bin/bash
NAMESPACE="${1:-codebase_b1988_app}"
docker build -t "$NAMESPACE" .