#!/usr/bin/env python3
"""
엑셀 파일을 파싱하여 작업 항목을 추출하는 스크립트
"""
import xml.etree.ElementTree as ET
import re

def parse_shared_strings(file_path):
    """sharedStrings.xml 에서 문자열 데이터를 추출"""
    tree = ET.parse(file_path)
    root = tree.getroot()
    
    namespace = {'sst': 'http://schemas.openxmlformats.org/spreadsheetml/2006/main'}
    
    strings = []
    for si in root.findall('.//sst:si', namespace):
        text_parts = []
        for r in si:
            t_elem = r.find('.//t', namespaces=namespace)
            if t_elem is not None and t_elem.text:
                text_parts.append(t_elem.text)
        strings.append(''.join(text_parts))
    
    return strings

def parse_sheet(file_path, strings):
    """시트 XML 에서 행 데이터를 추출"""
    tree = ET.parse(file_path)
    root = tree.getroot()
    
    namespace = {'main': 'http://schemas.openxmlformats.org/spreadsheetml/2006/main'}
    
    rows = []
    for row in root.findall('.//main:row', namespace):
        cells = []
        for cell in row.findall('.//main:c', namespace):
            cell_value = ''
            cell_type = cell.get('t', '')
            
            if cell_type == 's':  # shared string 참조
                v_elem = cell.find('.//main:v', namespace)
                if v_elem is not None and v_elem.text:
                    idx = int(v_elem.text)
                    if idx < len(strings):
                        cell_value = strings[idx]
            else:
                v_elem = cell.find('.//main:v', namespace)
                if v_elem is not None:
                    cell_value = v_elem.text
            
            cells.append(cell_value)
        
        if any(cells):  # 빈 행은 제외
            rows.append(cells)
    
    return rows

def main():
    # sharedStrings.xml 파싱
    strings = parse_shared_strings('temp_extracted/xl/sharedStrings.xml')
    print(f"총 {len(strings)} 개의 문자열 로드")
    
    # sheet1.xml 파싱
    rows = parse_sheet('temp_extracted/xl/worksheets/sheet1.xml', strings)
    
    print("\n=== 엑셀 시트 1 내용 ===\n")
    for i, row in enumerate(rows[:60], 1):  # 첫 60 행 표시
        print(f"행 {i}: {row}")

if __name__ == '__main__':
    main()
