pipeline {
    agent any
    stages {
        stage('Checkout GitHub Code') {
            steps {
                checkout scm
                echo 'API test project downloaded from GitHub'
            }
        }
        stage('Check Java and Maven') {
            steps {
                sh '''
                    if [ -x /opt/homebrew/bin/brew ]; then
                        BREW=/opt/homebrew/bin/brew
                    elif [ -x /usr/local/bin/brew ]; then
                        BREW=/usr/local/bin/brew
                    else
                        echo "Homebrew not found"
                        exit 1
                    fi
                    BREW_PREFIX=$($BREW --prefix)
                    export JAVA_HOME="$BREW_PREFIX/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
                    export PATH="$JAVA_HOME/bin:$BREW_PREFIX/bin:$PATH"
                    java -version
                    mvn -version
                '''
            }
        }
        stage('Validate Postman Collection & Environment') {
            steps {
                sh '''
                    BREW_PREFIX=$(/opt/homebrew/bin/brew --prefix 2>/dev/null || /usr/local/bin/brew --prefix)
                    export PATH="$BREW_PREFIX/bin:$PATH"
                    python3 -c '
import json
with open("postman/Shop_API.postman_collection.json") as f:
    col = json.load(f)
with open("postman/FakeStoreAPI.postman_environment.json") as f:
    env = json.load(f)
requests = [req for folder in col["item"] for req in folder.get("item", [])]
print("Collection:", col["info"]["name"], "| Total Requests:", len(requests))
print("Environment:", env["name"], "| Base URL:", env["values"][0]["value"])
assert len(requests) >= 5, "At least 5 API requests required"
'
                '''
            }
        }
        stage('Execute Automated API Tests') {
            steps {
                sh '''
                    BREW_PREFIX=$(/opt/homebrew/bin/brew --prefix 2>/dev/null || /usr/local/bin/brew --prefix)
                    export JAVA_HOME="$BREW_PREFIX/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
                    export PATH="$JAVA_HOME/bin:$BREW_PREFIX/bin:$PATH"
                    mvn clean test
                '''
            }
        }
    }
    post {
        always {
            junit allowEmptyResults: true,
                  testResults: 'target/surefire-reports/*.xml'
        }
    }
}
