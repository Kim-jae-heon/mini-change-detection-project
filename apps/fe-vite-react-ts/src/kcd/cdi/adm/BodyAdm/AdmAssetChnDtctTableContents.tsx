import { Box, TableCell, TableRow } from "@mui/material";
import type { DtoAdmPnuDetectMpng } from "../../dto/dto.adm.pnu.detect.mpng";
import { ADM_CHANGE_COLORS, ADM_COLORS, CHANGE_YN } from "./const";

export default function AdmAssetChnDtctTableContents({ row }: { row: DtoAdmPnuDetectMpng }) {
    const isChanged = row.chgYn === CHANGE_YN.YES;

    return (
        <TableRow hover>
            <TableCell align="center" sx={{ fontWeight: 600, color: ADM_COLORS.PRIMARY }}>{row.pnu}</TableCell>
            <TableCell align="center" sx={{ whiteSpace: 'nowrap' }}>{row.addr}</TableCell>
            <TableCell align="center">{row.cprsYr}</TableCell>
            <TableCell align="center">{row.crtrYr}</TableCell>
            <TableCell align="center">{row.chnDtctSno}</TableCell>
            <TableCell align="center">
                <Box sx={{
                    px: 1, py: 0.2, borderRadius: 0,
                    bgcolor: isChanged ? ADM_CHANGE_COLORS.CHG_Y_BG : ADM_CHANGE_COLORS.CHG_N_BG,
                    color: isChanged ? ADM_CHANGE_COLORS.CHG_Y_TEXT : ADM_CHANGE_COLORS.CHG_N_TEXT,
                    fontWeight: 800, fontSize: '0.75rem', display: 'inline-block'
                }}>
                    {row.chgYn}
                </Box>
            </TableCell>
            <TableCell align="center">{(row.chnDtctProb ? Number(row.chnDtctProb) : 0).toFixed(1)}%</TableCell>
            <TableCell align="center">{row.chnCd}</TableCell>
            <TableCell align="center">{row.bfClsCd}</TableCell>
            <TableCell align="center">{(row.bfClsProb ? Number(row.bfClsProb) : 0).toFixed(1)}%</TableCell>
            <TableCell align="center">{row.afClsCd}</TableCell>
            <TableCell align="center">{(row.afClsProb ? Number(row.afClsProb) : 0).toFixed(1)}%</TableCell>
            <TableCell align="center">{row.pnuSqms?.toLocaleString()}</TableCell>
            <TableCell align="center">{row.chnDtctSqms?.toLocaleString()}</TableCell>
            <TableCell align="center">{row.pnuDtctSqms?.toLocaleString()}</TableCell>
        </TableRow>
    );
}