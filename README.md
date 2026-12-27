# DevOps - AppGestionDesProjets

Projet DevOps individuel (module DevOps, UP ASI, ESPRIT) : application de gestion de projets
(backend Spring Boot, frontend Angular) livrée avec une chaîne complète d'intégration et de
livraison continues, de conteneurisation, de supervision et d'automatisation de l'infrastructure.

- **Étudiante** : Mariem Amdouni - classe 4Actuariat
- **Dépôt** : `4Actuariat_Amdouni`
- **Image Docker** : `mariemamdouni/amdounimariem_4actuariat_appgestiondesprojets`

## Structure du dépôt

```
4Actuariat_Amdouni/
├── backend/          API REST Spring Boot (Java 17, Maven) + Dockerfile
├── frontend/         Application Angular + Dockerfile
├── k8s/              Manifestes Kubernetes (namespace devops)
├── monitoring/       Prometheus (prometheus.yml) et règles d'alerte
├── iac/              Terraform + Ansible
├── microservices/    Eureka Server + 2 microservices
├── docker-compose.yml  MySQL + backend
├── Jenkinsfile       Pipeline CI/CD
└── README.md
```

## Application

Gestion de projets pour une organisation : **Entreprise**, **Equipe**, **Projet**, **ProjetDetaille**.
Endpoints REST : `/entreprise`, `/equipe`, `/projet`, `/projet-detaille` (opérations `all`, `get/{id}`,
`add`, `update`, `delete/{id}` et affectations entre entités).

Lancement local : `cd backend && mvn spring-boot:run` (port 8080), puis `cd frontend && npm install && ng serve`.

## Environnement

Machine virtuelle Ubuntu 22.04 (Vagrant + VirtualBox, IP privée `192.168.33.10`) avec Jenkins,
Docker, Minikube, SonarQube, Prometheus, Grafana, Terraform et Ansible.

## Pipeline CI/CD (Jenkinsfile)

Pipeline déclaratif lu depuis le dépôt (Pipeline script from SCM). Étapes :

1. **GIT** : récupération du code (`checkout scm`)
2. **Build** : `mvn clean compile`
3. **Tests** : `mvn test`
4. **SonarQube** : analyse de la qualité du code
5. **Quality Gate** : contrôle du seuil de qualité
6. **Package** : `mvn package`
7. **Docker Build** : construction de l'image (tags : numéro de build et `latest`)
8. **Docker Push** : publication sur Docker Hub
9. **Deploy to Kubernetes** : déploiement sur Minikube (namespace `devops`)

Paramètres : `RUN_SONAR` (active SonarQube et le Quality Gate) et `DEPLOY_K8S` (active le déploiement).
En fin de build, un **e-mail** de succès ou d'échec est envoyé. Le pipeline est déclenché
automatiquement par un **webhook GitHub** (exposé via ngrok pendant les tests).
Les identifiants (SonarQube, Docker Hub) sont stockés dans les credentials Jenkins, jamais dans le dépôt.

## Docker

- `backend/Dockerfile` et `frontend/Dockerfile` : images de l'API et de l'application Angular.
- `docker-compose.yml` : lance MySQL 8.0 (avec healthcheck) et le backend (port hôte 8081).

```
docker compose up -d
```

## Kubernetes (`k8s/`)

Déploiement dans le namespace `devops` : frontend (service NodePort 30080), MySQL (volume
persistant PV/PVC) et backend Spring Boot (ConfigMap et Secret). Les identifiants présents dans les
manifestes sont des valeurs de démonstration pour ce TP.

```
kubectl apply -f k8s/
kubectl get pods -n devops
```

## Supervision (`monitoring/`)

Prometheus collecte les métriques de la VM (Node Exporter), de Jenkins (plugin Prometheus) et du
backend (Spring Actuator + Micrometer, `/actuator/prometheus`). Grafana affiche un tableau de bord
(CPU de la VM, requêtes HTTP du backend, exécuteurs Jenkins). Des règles d'alerte
(`alert.rules.yml`) sont envoyées à Alertmanager.

## Infrastructure as Code (`iac/`)

- **Terraform** (`main.tf`) : crée un réseau Docker et un conteneur nginx (port 8088).
- **Ansible** (`playbook.yml`) : génère la page d'accueil servie par ce conteneur et vérifie qu'elle répond.

```
cd iac && terraform init && terraform apply
ansible-playbook playbook.yml
```

## Microservices (`microservices/`)

Découverte de services avec **Spring Cloud Netflix Eureka** :

| Service | Port | Rôle |
|---|---|---|
| `eureka-server` | 8761 | Registre de services (tableau de bord) |
| `service-projets` | 8082 | Expose `/projets`, s'enregistre auprès d'Eureka |
| `service-client` | 8083 | Appelle `service-projets` par son nom via `/appel` |

```
cd microservices/eureka-server && ./mvnw package && java -jar target/*SNAPSHOT.jar
```

## Jenkins distant

Un agent Jenkins (conteneur `jenkins/inbound-agent`, étiquette `docker-agent`) est connecté au
contrôleur et exécute un job de test (`agent { label 'docker-agent' }`). Il est réservé aux jobs qui
visent son étiquette, afin de ne pas perturber le pipeline principal.

## Stack technique

Spring Boot 4.1, Spring Data JPA, MySQL 8.0, Angular, Maven, Jenkins, SonarQube, Docker,
Kubernetes (Minikube), Prometheus, Grafana, Alertmanager, Terraform, Ansible, Spring Cloud Eureka.

## Auteur

Mariem Amdouni - ESPRIT - UP ASI - 4Actuariat
