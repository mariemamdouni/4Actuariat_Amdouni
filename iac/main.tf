terraform {
  required_providers {
    docker = {
      source  = "kreuzwerker/docker"
      version = "~> 3.0"
    }
  }
}

provider "docker" {}

resource "docker_network" "iac" {
  name = "iac-network"
}

resource "docker_image" "nginx" {
  name         = "nginx:alpine"
  keep_locally = true
}

resource "docker_container" "web" {
  name  = "iac-web"
  image = docker_image.nginx.image_id

  networks_advanced {
    name = docker_network.iac.name
  }

  ports {
    internal = 80
    external = 8088
  }

  volumes {
    host_path      = "/home/vagrant/iac/site"
    container_path = "/usr/share/nginx/html"
    read_only      = true
  }
}
