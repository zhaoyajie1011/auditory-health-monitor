import docx
doc = docx.Document('D:/java-workspace/auditory-health-monitor/doc/耳鼻喉患者管理开发需求.docx')
for p in doc.paragraphs:
    if p.text.strip():
        print(p.text)
# Also print tables
for table in doc.tables:
    for row in table.rows:
        print(' | '.join(cell.text.strip() for cell in row.cells))

