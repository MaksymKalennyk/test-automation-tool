#!/bin/sh

# Start the Docker daemon in the background
dockerd --userland-proxy=false &

# Wait for the Docker daemon to start
timeout 20 sh -c 'until docker info 2>/dev/null; do echo "Waiting for Docker to start..."; sleep 1; done'

if [ $? -ne 0 ]; then
  echo "Docker daemon failed to start"
  exit 1
fi

# Run the main command
exec "$@"