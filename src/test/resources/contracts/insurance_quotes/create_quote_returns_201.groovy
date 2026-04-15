import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "POST /insurance-quotes - valid request returns 201"
    request {
        method POST()
        url '/insurance-quotes'
        headers {
            contentType(applicationJson())
        }
        body([
                product_id                  : "1b2da7cc-b367-4196-8a78-9cfeec21f587",
                offer_id                    : "adc56d77-348c-4bf0-a9f2-0cb8d7c70c56",
                category                    : "HOME",
                total_monthly_premium_amount: 100,
                total_coverage_amount       : 600000,
                coverages                   : ["Fire": 500000, "Natural disasters": 100000],
                assistances                 : ["24h Locksmith"],
                customer                    : [
                        document_number: "36205578900",
                        name           : "John Wick",
                        type           : "NATURAL",
                        gender         : "MALE",
                        date_of_birth  : "1973-05-02",
                        email          : "johnwick@gmail.com",
                        phone_number   : 11950503030
                ]
        ])
    }
    response {
        status CREATED()
    }
}
