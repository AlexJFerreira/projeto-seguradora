import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "GET /insurance-quotes/{id} - non-existing id returns 404"
    request {
        method GET()
        url '/insurance-quotes/9999'
    }
    response {
        status NOT_FOUND()
    }
}
