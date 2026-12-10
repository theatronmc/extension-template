plugins {
    kotlin("jvm")
    id("com.apeyron.theatron.extension")
}

theatron {
    extension {
        name = "Basic example"
        description = "Greets players when they join."
        blueprint = "com.example.basic.BasicBlueprint"
        artifactName = "example-basic"
    }
}
