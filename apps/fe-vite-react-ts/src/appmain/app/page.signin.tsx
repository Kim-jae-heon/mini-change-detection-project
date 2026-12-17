import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Box, Button, TextField } from '@mui/material';
import { appSignin } from './app.signin';
import { appConst } from './app.const';

interface PageSigninProps {
    gotoIfSignedIn?: string;
}

export const PageSignin: React.FC<PageSigninProps> = (props: PageSigninProps) => {

    const navigate = useNavigate();

    const [userId, setUserId] = useState<string>('admin');
    const [passwd, setPasswd] = useState<string>('admin!123');

    const handleSignin = () => {
        if (!userId || !passwd) {
            return;
        }
        if (userId === 'SYSTEM' && passwd !== 'SYSTEM!123') {
            alert('Invalid password for SYSTEM user.');
            return;
        }
        if (userId === 'admin' && passwd !== 'admin!123') {
            alert('Invalid password for admin user.');
            return;
        }
        appSignin.setSignin({
            token: `userId=${userId};passwd=${passwd};`,
            userId: userId,
            passwd: passwd,
        });
        navigate(props.gotoIfSignedIn ?? appConst.ROUTER.PAGE.HOME.path);
    };

    const handleKeyDown = (e: React.KeyboardEvent) => {
        if (e.key === 'Enter') {
            handleSignin();
        }
    };

    return (
        <Box sx={{ width: '100%', height: '100vh', display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center' }}>
            <Box sx={{ gap: 0, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center' }}>
                <Box>
                    <TextField
                        id='userid'
                        label="User ID"
                        margin='dense'
                        color="primary"
                        size="small"
                        variant="outlined"
                        value={userId || ''}
                        onChange={(e) => setUserId(e.target.value)}
                    />
                </Box>
                <Box>
                    <TextField
                        type="password"
                        id='passwd'
                        label="Password"
                        margin='dense'
                        color="primary"
                        variant="outlined"
                        size="small"
                        value={passwd}
                        onChange={(e) => setPasswd(e.target.value)}
                        onKeyDown={handleKeyDown}
                    />
                </Box>
                <Button
                    disabled={!userId || !passwd}
                    color='primary'
                    size='small'
                    variant='contained'
                    sx={{ mt: 1, width: '100%', textTransform: 'none' }}
                    onClick={() => {
                        handleSignin();
                    }}
                >
                    Signin
                </Button>
            </Box>
        </Box>
    );

};
