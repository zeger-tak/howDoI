# Docker Desktop

## Docker or Testcontainers cannot find Docker
Typical messages:
- `open //./pipe/dockerDesktopLinuxEngine: The system cannot find the file specified`
- `Cannot connect to the Docker daemon`
- Testcontainers: `Could not find a valid Docker environment`

Usually Docker Desktop is not running. Start it, wait until it is ready, and check that the server answers:
```powershell
docker version
```

See [Docker Desktop](https://docs.docker.com/desktop/) and [Testcontainers: supported Docker environments](https://java.testcontainers.org/supported_docker_environment/).
