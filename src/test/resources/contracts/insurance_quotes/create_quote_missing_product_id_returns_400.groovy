import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "POST /insurance-quotes - missing product_id returns 400"
    request {
        method POST()
        url '/insurance-quotes'
        headers {
            contentType(applicationJson())
        }
        body([
                offer_id                    : "adc56d77-348c-4bf0-a9f2-0cb8d7c70c56",
                category                    : "HOME",
                total_monthly_premium_amount: 100,
                total_coverage_amount       : 600000,
                coverages                   : ["Fire": 500000],
                assistances                 : ["24h Locksmith"],
                customer                    : [
                        document_number: "36205578900",
                        name           : "John Wick",
                        type           : "NATURAL",
                        gender         : "MALE",
                        date_of_birth  : "1973-05-02"
                ]
        ])
    }
    response {
        status BAD_REQUEST()
    }
}
