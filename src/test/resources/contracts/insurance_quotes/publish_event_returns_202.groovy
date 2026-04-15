import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "POST /insurance-quotes/events - valid event returns 202"
    request {
        method POST()
        url '/insurance-quotes/events'
        headers {
            contentType(applicationJson())
        }
        body([
                id                       : 1,
                productId                : "1b2da7cc-b367-4196-8a78-9cfeec21f587",
                offerId                  : "adc56d77-348c-4bf0-a9f2-0cb8d7c70c56",
                category                 : "HOME",
                totalMonthlyPremiumAmount: 100,
                totalCoverageAmount      : 600000,
                coverages                : ["Fire": 500000],
                assistances              : ["24h Locksmith"]
        ])
    }
    response {
        status ACCEPTED()
    }
}
