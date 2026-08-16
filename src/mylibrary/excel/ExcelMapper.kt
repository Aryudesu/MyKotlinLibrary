package mylibrary.excel

import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.Row
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.Closeable
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate
import java.time.LocalDateTime

/** Apache POIの0始まり行・列APIを提供する軽量ラッパー。 */
class ExcelMapper private constructor(val workbook: Workbook, var sheet: Sheet) : Closeable {
    companion object {
        fun open(path: Path, sheetIndex: Int = 0): ExcelMapper {
            val workbook = Files.newInputStream(path).use { XSSFWorkbook(it) }
            return ExcelMapper(workbook, workbook.getSheetAt(sheetIndex))
        }

        fun create(sheetName: String = "Sheet1"): ExcelMapper {
            val workbook = XSSFWorkbook()
            return ExcelMapper(workbook, workbook.createSheet(sheetName))
        }
    }

    fun selectSheet(index: Int): ExcelMapper = apply { sheet = workbook.getSheetAt(index) }

    fun selectSheet(name: String): ExcelMapper = apply {
        sheet = requireNotNull(workbook.getSheet(name)) { "Sheet not found: $name" }
    }

    fun value(row: Int, column: Int): Any? {
        val cell = sheet.getRow(row)?.getCell(column) ?: return null
        return when (cell.cellType) {
            CellType.STRING -> cell.stringCellValue
            CellType.NUMERIC -> if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                cell.localDateTimeCellValue
            } else cell.numericCellValue
            CellType.BOOLEAN -> cell.booleanCellValue
            CellType.FORMULA -> cell.cellFormula
            CellType.BLANK -> null
            else -> cell.toString()
        }
    }

    fun set(row: Int, column: Int, value: Any?): ExcelMapper = apply {
        val cell = cell(row, column)
        when (value) {
            null -> cell.setBlank()
            is String -> cell.setCellValue(value)
            is Number -> cell.setCellValue(value.toDouble())
            is Boolean -> cell.setCellValue(value)
            is LocalDate -> cell.setCellValue(value)
            is LocalDateTime -> cell.setCellValue(value)
            else -> cell.setCellValue(value.toString())
        }
    }

    fun formula(row: Int, column: Int, formula: String): ExcelMapper = apply {
        cell(row, column).cellFormula = formula
    }

    fun copyStyle(fromRow: Int, fromColumn: Int, toRow: Int, toColumn: Int): ExcelMapper = apply {
        val source = requireNotNull(sheet.getRow(fromRow)?.getCell(fromColumn))
        cell(toRow, toColumn).cellStyle = source.cellStyle
    }

    fun merge(firstRow: Int, lastRow: Int, firstColumn: Int, lastColumn: Int): ExcelMapper = apply {
        sheet.addMergedRegion(org.apache.poi.ss.util.CellRangeAddress(firstRow, lastRow, firstColumn, lastColumn))
    }

    fun save(path: Path) {
        path.parent?.let(Files::createDirectories)
        Files.newOutputStream(path).use(workbook::write)
    }

    private fun cell(row: Int, column: Int): Cell {
        require(row >= 0 && column >= 0)
        val targetRow: Row = sheet.getRow(row) ?: sheet.createRow(row)
        return targetRow.getCell(column) ?: targetRow.createCell(column)
    }

    override fun close() = workbook.close()
}
