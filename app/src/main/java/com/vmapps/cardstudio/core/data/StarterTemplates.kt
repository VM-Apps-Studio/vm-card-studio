package com.vmapps.cardstudio.core.data

import com.vmapps.cardstudio.core.engine.EditorEngine

/**
 * Generic institutional starter templates only.
 * STRICT POLICY: Zero government-issued identity documents (Aadhaar, PAN, Voter ID, Passport, Driving Licence) or emblems.
 */
object StarterTemplates {

    enum class StarterKind(val displayNameEn: String, val displayNameHi: String) {
        SCHOOL_ID("School ID", "स्कूल आईडी"),
        EMPLOYEE_ID("Employee ID", "कर्मचारी आईडी"),
        CERTIFICATE("Certificate", "प्रमाणपत्र"),
        MARKSHEET("Marksheet", "अंकतालिका"),
        VISITOR_PASS("Visitor Pass", "विज़िटर पास")
    }

    fun build(kind: StarterKind): CardProject {
        return when (kind) {
            StarterKind.SCHOOL_ID -> CardProject(
                name = kind.displayNameEn,
                setup = DocumentSetup(PageSizePreset.CR80, Orientation.LANDSCAPE, 85.6, 54.0, 0.0, 3.0, true),
                frontElements = EditorEngine.normalizeZ(
                    listOf(
                        CardElement(name = "School Name", type = ElementType.STATIC_TEXT, xMm = 4.0, yMm = 3.0, widthMm = 77.6, heightMm = 7.0, text = "Institution Name", textStyle = TextStyleConfig(fontSizePt = 11f, bold = true, horizontalAlign = HorizontalAlign.CENTER)),
                        CardElement(name = "Photo", type = ElementType.PHOTO, xMm = 5.0, yMm = 14.0, widthMm = 20.0, heightMm = 24.0, photoShape = PhotoShape.ROUNDED, boxStyle = BoxStyleConfig(borderEnabled = true, fillEnabled = true), fieldMeta = FieldMeta("photo", "Photo", FieldType.IMAGE)),
                        CardElement(name = "Name", type = ElementType.DYNAMIC_FIELD, xMm = 29.0, yMm = 15.0, widthMm = 50.0, heightMm = 6.5, text = "{{name}}", textStyle = TextStyleConfig(fontSizePt = 10f, bold = true), fieldMeta = FieldMeta("name", "Name", FieldType.TEXT, true)),
                        CardElement(name = "Roll No", type = ElementType.LABEL_VALUE, xMm = 29.0, yMm = 23.0, widthMm = 50.0, heightMm = 6.0, labelPrefix = "Roll: ", text = "{{roll_no}}", fieldMeta = FieldMeta("roll_no", "Roll No", FieldType.TEXT, true)),
                        CardElement(name = "QR", type = ElementType.QR_CODE, xMm = 64.0, yMm = 34.0, widthMm = 15.0, heightMm = 15.0, text = "{{roll_no}}", fieldMeta = FieldMeta("qr", "QR", FieldType.TEXT))
                    )
                )
            )
            StarterKind.EMPLOYEE_ID -> CardProject(
                name = kind.displayNameEn,
                setup = DocumentSetup(PageSizePreset.CR80, Orientation.LANDSCAPE, 85.6, 54.0, 0.0, 3.0, true),
                frontElements = EditorEngine.normalizeZ(
                    listOf(
                        CardElement(name = "Company", type = ElementType.STATIC_TEXT, xMm = 4.0, yMm = 3.0, widthMm = 77.6, heightMm = 7.0, text = "Organization Name", textStyle = TextStyleConfig(fontSizePt = 11f, bold = true)),
                        CardElement(name = "Photo", type = ElementType.PHOTO, xMm = 5.0, yMm = 14.0, widthMm = 20.0, heightMm = 24.0, photoShape = PhotoShape.CIRCLE, boxStyle = BoxStyleConfig(borderEnabled = true, fillEnabled = true), fieldMeta = FieldMeta("photo", "Photo", FieldType.IMAGE)),
                        CardElement(name = "Name", type = ElementType.DYNAMIC_FIELD, xMm = 29.0, yMm = 15.0, widthMm = 50.0, heightMm = 6.5, text = "{{name}}", fieldMeta = FieldMeta("name", "Name", FieldType.TEXT, true)),
                        CardElement(name = "Emp ID", type = ElementType.LABEL_VALUE, xMm = 29.0, yMm = 23.0, widthMm = 50.0, heightMm = 6.0, labelPrefix = "ID: ", text = "{{emp_id}}", fieldMeta = FieldMeta("emp_id", "Emp ID", FieldType.TEXT, true)),
                        CardElement(name = "Barcode", type = ElementType.BARCODE_128, xMm = 5.0, yMm = 42.0, widthMm = 45.0, heightMm = 8.0, text = "{{emp_id}}", fieldMeta = FieldMeta("barcode", "Barcode", FieldType.TEXT))
                    )
                )
            )
            StarterKind.CERTIFICATE -> CardProject(
                name = kind.displayNameEn,
                setup = DocumentSetup(PageSizePreset.A4, Orientation.LANDSCAPE, 297.0, 210.0, 3.0, 12.0, false),
                frontElements = EditorEngine.normalizeZ(
                    listOf(
                        CardElement(name = "Title", type = ElementType.STATIC_TEXT, xMm = 20.0, yMm = 25.0, widthMm = 257.0, heightMm = 18.0, text = "CERTIFICATE OF MERIT", textStyle = TextStyleConfig(fontSizePt = 26f, bold = true, horizontalAlign = HorizontalAlign.CENTER)),
                        CardElement(name = "Recipient", type = ElementType.DYNAMIC_FIELD, xMm = 40.0, yMm = 90.0, widthMm = 217.0, heightMm = 16.0, text = "{{name}}", textStyle = TextStyleConfig(fontSizePt = 22f, bold = true, horizontalAlign = HorizontalAlign.CENTER), fieldMeta = FieldMeta("name", "Name", FieldType.TEXT, true)),
                        CardElement(name = "Issue Date", type = ElementType.ISSUE_DATE, xMm = 30.0, yMm = 165.0, widthMm = 60.0, heightMm = 10.0, text = "{{date}}", fieldMeta = FieldMeta("date", "Date", FieldType.DATE)),
                        CardElement(name = "Signature", type = ElementType.SIGNATURE, xMm = 207.0, yMm = 160.0, widthMm = 60.0, heightMm = 18.0)
                    )
                )
            )
            StarterKind.MARKSHEET -> CardProject(
                name = kind.displayNameEn,
                setup = DocumentSetup(PageSizePreset.A4, Orientation.PORTRAIT, 210.0, 297.0, 3.0, 10.0, false),
                frontElements = EditorEngine.normalizeZ(
                    listOf(
                        CardElement(name = "Header", type = ElementType.STATIC_TEXT, xMm = 15.0, yMm = 15.0, widthMm = 180.0, heightMm = 14.0, text = "STATEMENT OF MARKS", textStyle = TextStyleConfig(fontSizePt = 18f, bold = true, horizontalAlign = HorizontalAlign.CENTER)),
                        CardElement(name = "Student Name", type = ElementType.LABEL_VALUE, xMm = 15.0, yMm = 40.0, widthMm = 110.0, heightMm = 8.0, labelPrefix = "Name: ", text = "{{name}}", fieldMeta = FieldMeta("name", "Name", FieldType.TEXT, true)),
                        CardElement(name = "Marks Table", type = ElementType.TABLE, xMm = 15.0, yMm = 65.0, widthMm = 180.0, heightMm = 120.0, boxStyle = BoxStyleConfig(borderEnabled = true, fillEnabled = true)),
                        CardElement(name = "Result", type = ElementType.LABEL_VALUE, xMm = 15.0, yMm = 200.0, widthMm = 90.0, heightMm = 10.0, labelPrefix = "Result: ", text = "{{result}}", fieldMeta = FieldMeta("result", "Result", FieldType.TEXT), conditionalRules = listOf(ConditionalStyleRule("Fail", "#C5221F", bold = true), ConditionalStyleRule("Pass", "#1A7A43", bold = true)))
                    )
                )
            )
            StarterKind.VISITOR_PASS -> CardProject(
                name = kind.displayNameEn,
                setup = DocumentSetup(PageSizePreset.CR80, Orientation.PORTRAIT, 54.0, 85.6, 0.0, 3.0, false),
                frontElements = EditorEngine.normalizeZ(
                    listOf(
                        CardElement(name = "Badge Title", type = ElementType.STATIC_TEXT, xMm = 3.0, yMm = 4.0, widthMm = 48.0, heightMm = 8.0, text = "VISITOR PASS", textStyle = TextStyleConfig(fontSizePt = 12f, bold = true, horizontalAlign = HorizontalAlign.CENTER)),
                        CardElement(name = "Visitor Name", type = ElementType.DYNAMIC_FIELD, xMm = 4.0, yMm = 20.0, widthMm = 46.0, heightMm = 8.0, text = "{{name}}", fieldMeta = FieldMeta("name", "Name", FieldType.TEXT, true)),
                        CardElement(name = "Serial", type = ElementType.AUTO_SERIAL, xMm = 4.0, yMm = 40.0, widthMm = 46.0, heightMm = 7.0, text = "VP-0001", fieldMeta = FieldMeta("serial", "Serial", FieldType.NUMBER)),
                        CardElement(name = "QR", type = ElementType.QR_CODE, xMm = 17.0, yMm = 56.0, widthMm = 20.0, heightMm = 20.0, text = "{{serial}}", fieldMeta = FieldMeta("qr", "QR", FieldType.TEXT))
                    )
                )
            )
        }
    }
}
