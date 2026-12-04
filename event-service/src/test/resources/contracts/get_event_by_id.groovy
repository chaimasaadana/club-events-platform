import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "returns an event by id"

    request {
        method GET()
        urlPath("/events/1")
    }

    response {
        status OK()
        headers {
            contentType(applicationJson())
        }
        body([
                id       : 1,
                title    : "Hackathon",
                capacity : 50,
                clubId   : 1,
                managerId: 2
        ])
    }
}
