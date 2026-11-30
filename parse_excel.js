#!/usr/bin/env node
/**
 * 엑셀 파일을 파싱하여 작업 항목을 추출하는 스크립트
 */
const fs = require('fs');
const path = require('path');

function parseSharedStrings(filePath) {
    const xml = fs.readFileSync(filePath, 'utf-8');
    const strings = [];
    
    // <si> 태그 안의 텍스트 추출
    const siRegex = /<si[^>]*>([\s\S]*?)<\/si>/g;
    let match;
    
    while ((match = siRegex.exec(xml)) !== null) {
        let text = match[1];
        // XML 태그 제거 및 텍스트 결합
        text = text.replace(/<[^>]*>/g, '');
        strings.push(text.trim());
    }
    
    return strings;
}

function parseSheet(filePath, strings) {
    const xml = fs.readFileSync(filePath, 'utf-8');
    const rows = [];
    
    // <row> 태그 추출
    const rowRegex = /<row[^>]*>([\s\S]*?)<\/row>/g;
    let rowMatch;
    
    while ((rowMatch = rowRegex.exec(xml)) !== null) {
        const rowContent = rowMatch[1];
        const cells = [];
        
        // <c> (cell) 태그 추출
        const cellRegex = /<c[^>]*>([\s\S]*?)<\/c>/g;
        let cellMatch;
        
        while ((cellMatch = cellRegex.exec(rowContent)) !== null) {
            const cellContent = cellMatch[1];
            const cellAttrs = cellMatch[0];
            
            let cellValue = '';
            
            // cell type 확인
            const typeMatch = cellAttrs.match(/t="([^"]*)"/);
            const cellType = typeMatch ? typeMatch[1] : '';
            
            // <v> 태그에서 값 추출
            const vMatch = cellContent.match(/<v[^>]*>([^<]*)<\/v>/);
            
            if (cellType === 's') {
                // shared string 참조
                if (vMatch && vMatch[1]) {
                    const idx = parseInt(vMatch[1], 10);
                    if (idx < strings.length) {
                        cellValue = strings[idx];
                    }
                }
            } else {
                // 직접 값
                if (vMatch) {
                    cellValue = vMatch[1];
                }
            }
            
            cells.push(cellValue);
        }
        
        if (cells.some(c => c !== '')) {
            rows.push(cells);
        }
    }
    
    return rows;
}

function main() {
    const baseDir = path.join(__dirname, 'temp_extracted', 'xl');
    
    // sharedStrings.xml 파싱
    const stringsPath = path.join(baseDir, 'sharedStrings.xml');
    const strings = parseSharedStrings(stringsPath);
    
    // sheet1.xml 파싱
    const sheetPath = path.join(baseDir, 'worksheets', 'sheet1.xml');
    const rows = parseSheet(sheetPath, strings);
    
    // 모든 영역과 목표 시기 조합 확인
    console.log('=== 모든 영역 + 목표 시기 조합 ===\n');
    const combinations = new Set();
    rows.slice(1).forEach(row => {
        const key = `${row[2] || '없음'} | ${row[5] || '없음'}`;
        combinations.add(key);
    });
    
    Array.from(combinations).sort().forEach(c => {
        console.log(c);
    });
    
    console.log('\n\n=== 12 월 1 주차 관련 모든 작업 (raw 확인) ===\n');
    
    // raw 데이터로 12 월 확인
    rows.slice(1).forEach((row, idx) => {
        if (row[5] && String(row[5]).includes('12')) {
            console.log(`${idx + 1}. [${row[1]}] ${row[3]}`);
            console.log(`   상세 내용: ${row[4]}`);
            console.log(`   영역: "${row[2]}"`);
            console.log(`   목표 시기: "${row[5]}" (length: ${row[5]?.length})`);
            console.log('');
        }
    });
}

main();
