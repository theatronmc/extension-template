plugins {
    kotlin("jvm")
    id("com.apeyron.theatron.extension")
}

dependencies {
    compileOnly("net.luckperms:api:5.4")
}

theatron {
    extension {
        name = "LuckPerms example"
        description = "Checks and changes LuckPerms group membership."
        blueprint = "com.example.luckperms.LuckPermsBlueprint"
        artifactName = "example-luckperms"
        paper {
            dependency("LuckPerms", "5.4..<6")
        }
    }
}
